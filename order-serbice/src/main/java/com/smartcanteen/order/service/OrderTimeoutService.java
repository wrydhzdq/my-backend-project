package com.smartcanteen.order.service;

import com.smartcanteen.order.entity.Order;
import com.smartcanteen.order.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@EnableScheduling
@RequiredArgsConstructor
public class OrderTimeoutService {

    private final RedisTemplate<String, String> redisTemplate;
    private final OrderMapper orderMapper;
    private final OrderService orderService;

    private static final String ORDER_TIMEOUT_KEY = "order:timeout";

    /**
     * 订单创建时调用，加入延迟队列
     */
    public void addToTimeoutQueue(Long orderId, int timeoutMinutes) {
        long expireTime = System.currentTimeMillis() + (timeoutMinutes * 60 * 1000);
        redisTemplate.opsForZSet().add(ORDER_TIMEOUT_KEY, String.valueOf(orderId), expireTime);
        log.info("订单加入延迟队列: orderId={}, 超时时间={}分钟后", orderId, timeoutMinutes);
    }

    /**
     * 订单支付成功时调用，从延迟队列移除
     */
    public void removeFromTimeoutQueue(Long orderId) {
        redisTemplate.opsForZSet().remove(ORDER_TIMEOUT_KEY, String.valueOf(orderId));
        log.info("订单从延迟队列移除: orderId={}", orderId);
    }

    /**
     * 定时扫描过期的订单（每30秒执行一次）
     */
    @Scheduled(fixedDelay = 30000)
    public void checkTimeoutOrders() {
        long now = System.currentTimeMillis();
        Set<String> timeoutOrders = redisTemplate.opsForZSet().rangeByScore(ORDER_TIMEOUT_KEY, 0, now);

        if (timeoutOrders == null || timeoutOrders.isEmpty()) {
            return;
        }

        for (String orderIdStr : timeoutOrders) {
            Long orderId = Long.valueOf(orderIdStr);
            try {
                Order order = orderMapper.selectById(orderId);
                if (order != null && order.getStatus() == 0) {
                    log.info("发现超时订单: orderId={}, orderNo={}", orderId, order.getOrderNo());
                    orderService.cancelOrderByTimeout(orderId);
                }
                // 无论是否取消成功，都从队列中移除
                redisTemplate.opsForZSet().remove(ORDER_TIMEOUT_KEY, orderIdStr);
            } catch (Exception e) {
                log.error("处理超时订单失败: orderId={}", orderId, e);
            }
        }
    }
}