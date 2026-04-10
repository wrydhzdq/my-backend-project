package com.smartcanteen.queue.client;

import com.smartcanteen.queue.dto.OrderDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderClientFallbackFactory implements FallbackFactory<OrderClient> {

    @Override
    public OrderClient create(Throwable cause) {
        log.error("OrderClient调用失败: {}", cause.getMessage());
        return new OrderClient() {
            @Override
            public OrderDTO getOrderById(Long orderId) {
                log.error("获取订单信息失败，orderId={}", orderId);
                return null;
            }
        };
    }
}