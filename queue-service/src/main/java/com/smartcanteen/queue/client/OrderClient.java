package com.smartcanteen.queue.client;

import com.smartcanteen.queue.dto.OrderDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "order-service", fallbackFactory = OrderClientFallbackFactory.class)
public interface OrderClient {

    @GetMapping("/api/order/inner/{orderId}")
    OrderDTO getOrderById(@PathVariable("orderId") Long orderId);
}