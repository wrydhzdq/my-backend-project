package com.smartcanteen.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcanteen.order.dto.CreateOrderRequest;
import com.smartcanteen.order.dto.OrderVO;
import com.smartcanteen.order.entity.Order;

public interface OrderService extends IService<Order> {

    OrderVO createOrder(CreateOrderRequest request, Long userId);

    boolean payOrder(Long orderId, Long userId);

    boolean cancelOrder(Long orderId, Long userId);

    boolean cancelOrderByTimeout(Long orderId);  // 新增：系统自动取消

    boolean pickupOrder(Long orderId, Long userId);

    OrderVO getOrderDetail(Long orderId, Long userId);
}