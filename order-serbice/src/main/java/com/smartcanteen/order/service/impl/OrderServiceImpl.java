package com.smartcanteen.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcanteen.order.client.DishClient;
import com.smartcanteen.order.client.UserClient;
import com.smartcanteen.order.dto.*;
import com.smartcanteen.order.entity.Order;
import com.smartcanteen.order.entity.OrderItem;
import com.smartcanteen.order.mapper.OrderItemMapper;
import com.smartcanteen.order.mapper.OrderMapper;
import com.smartcanteen.order.service.OrderService;
import com.smartcanteen.order.service.OrderTimeoutService;
import com.smartcanteen.order.utils.OrderNoGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final OrderItemMapper orderItemMapper;
    private final UserClient userClient;
    private final DishClient dishClient;
    private final OrderTimeoutService orderTimeoutService;

    @Value("${order.timeout-minutes:30}")
    private Integer timeoutMinutes;

    /**
     * 记录扣减的库存，用于补偿回滚
     */
    private static class DeductedItem {
        Long dishId;
        Integer quantity;
        DeductedItem(Long dishId, Integer quantity) {
            this.dishId = dishId;
            this.quantity = quantity;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(CreateOrderRequest request, Long userId) {
        log.info("创建订单: userId={}", userId);

        // 记录已扣减的库存，用于补偿
        List<DeductedItem> deductedItems = new ArrayList<>();

        try {
            // 1. 验证用户
            UserDTO user = userClient.getUserById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }

            // 2. 验证菜品并计算金额
            List<OrderItem> items = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;

            for (CreateOrderRequest.OrderItemDTO itemDTO : request.getItems()) {
                DishDTO dish = dishClient.getDishById(itemDTO.getDishId());
                if (dish == null) {
                    throw new RuntimeException("菜品不存在: " + itemDTO.getDishId());
                }
                if (dish.getStatus() != 1) {
                    throw new RuntimeException("菜品已下架: " + dish.getName());
                }

                // 扣减库存
                boolean stockResult = dishClient.decreaseStock(itemDTO.getDishId(), itemDTO.getQuantity());
                if (!stockResult) {
                    throw new RuntimeException("库存不足: " + dish.getName());
                }
                // 记录已扣减的库存
                deductedItems.add(new DeductedItem(itemDTO.getDishId(), itemDTO.getQuantity()));

                BigDecimal itemTotal = dish.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity()));
                totalAmount = totalAmount.add(itemTotal);

                OrderItem item = new OrderItem();
                item.setDishId(dish.getId());
                item.setDishName(dish.getName());
                item.setDishImage(dish.getImage());
                item.setPrice(dish.getPrice());
                item.setQuantity(itemDTO.getQuantity());
                item.setSubtotal(itemTotal);
                item.setFlavor(itemDTO.getFlavor());
                items.add(item);
            }

            // 3. 创建订单
            Order order = new Order();
            order.setOrderNo(OrderNoGenerator.generate());
            order.setUserId(userId);
            order.setTotalAmount(totalAmount);
            order.setDiscountAmount(BigDecimal.ZERO);
            order.setPaidAmount(totalAmount);
            order.setStatus(0);
            order.setRemark(request.getRemark());
            this.save(order);

            // 4. 保存订单明细
            for (OrderItem item : items) {
                item.setOrderId(order.getId());
                orderItemMapper.insert(item);
            }

            // 5. 加入延迟队列（30分钟后自动取消）
            orderTimeoutService.addToTimeoutQueue(order.getId(), timeoutMinutes);

            log.info("订单创建成功: orderId={}, orderNo={}", order.getId(), order.getOrderNo());
            return buildOrderVO(order, items);

        } catch (Exception e) {
            // 补偿：恢复已扣减的库存
            log.error("订单创建失败，开始补偿恢复库存: {}", e.getMessage());
            for (DeductedItem item : deductedItems) {
                try {
                    dishClient.increaseStock(item.dishId, item.quantity);
                    log.info("补偿恢复库存成功: dishId={}, quantity={}", item.dishId, item.quantity);
                } catch (Exception ex) {
                    log.error("补偿恢复库存失败: dishId={}, quantity={}", item.dishId, item.quantity, ex);
                }
            }
            throw e;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(Long orderId, Long userId) {
        log.info("支付订单: orderId={}", orderId);

        Order order = this.getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不正确，无法支付");
        }

        // 扣减余额
        boolean balanceResult = userClient.deductBalance(userId, order.getPaidAmount());
        if (!balanceResult) {
            throw new RuntimeException("余额不足，支付失败");
        }

        // 更新订单状态
        order.setStatus(1);
        order.setPaymentTime(LocalDateTime.now());
        this.updateById(order);

        // 支付成功，从延迟队列移除
        orderTimeoutService.removeFromTimeoutQueue(orderId);

        log.info("订单支付成功: orderId={}", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId, Long userId) {
        log.info("取消订单: orderId={}", orderId);

        Order order = this.getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不正确，无法取消");
        }

        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
        );
        for (OrderItem item : items) {
            try {
                dishClient.increaseStock(item.getDishId(), item.getQuantity());
                log.info("取消订单恢复库存成功: dishId={}, quantity={}", item.getDishId(), item.getQuantity());
            } catch (Exception e) {
                log.error("取消订单恢复库存失败: dishId={}", item.getDishId(), e);
            }
        }

        order.setStatus(3);
        order.setCancelTime(LocalDateTime.now());
        this.updateById(order);

        // 从延迟队列移除
        orderTimeoutService.removeFromTimeoutQueue(orderId);

        log.info("订单取消成功: orderId={}", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrderByTimeout(Long orderId) {
        log.info("系统自动取消超时订单: orderId={}", orderId);

        Order order = this.getById(orderId);
        if (order == null || order.getStatus() != 0) {
            return false;
        }

        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
        );
        for (OrderItem item : items) {
            try {
                dishClient.increaseStock(item.getDishId(), item.getQuantity());
                log.info("超时取消恢复库存成功: dishId={}, quantity={}", item.getDishId(), item.getQuantity());
            } catch (Exception e) {
                log.error("超时取消恢复库存失败: dishId={}", item.getDishId(), e);
            }
        }

        order.setStatus(3);
        order.setCancelTime(LocalDateTime.now());
        this.updateById(order);

        log.info("超时订单自动取消成功: orderId={}", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean pickupOrder(Long orderId, Long userId) {
        log.info("取餐: orderId={}", orderId);

        Order order = this.getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单未支付，无法取餐");
        }

        order.setStatus(2);
        order.setPickupTime(LocalDateTime.now());
        this.updateById(order);

        log.info("取餐成功: orderId={}", orderId);
        return true;
    }

    @Override
    public OrderVO getOrderDetail(Long orderId, Long userId) {
        Order order = this.getById(orderId);
        if (order == null) {
            return null;
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权查看此订单");
        }

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
        );

        return buildOrderVO(order, items);
    }

    private OrderVO buildOrderVO(Order order, List<OrderItem> items) {
        OrderVO vo = new OrderVO();
        BeanUtil.copyProperties(order, vo);

        String[] statusDesc = {"待支付", "已支付", "已取餐", "已取消"};
        if (order.getStatus() >= 0 && order.getStatus() < statusDesc.length) {
            vo.setStatusDesc(statusDesc[order.getStatus()]);
        }

        List<OrderItemVO> itemVOs = items.stream().map(item -> {
            OrderItemVO itemVO = new OrderItemVO();
            BeanUtil.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList());
        vo.setItems(itemVOs);

        return vo;
    }
}