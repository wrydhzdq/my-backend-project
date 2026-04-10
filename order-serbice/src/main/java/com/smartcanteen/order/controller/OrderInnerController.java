// order-service/src/main/java/com/smartcanteen/order/controller/OrderInnerController.java
package com.smartcanteen.order.controller;

import com.smartcanteen.order.dto.OrderDTO;
import com.smartcanteen.order.entity.Order;
import com.smartcanteen.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/order/inner")
@RequiredArgsConstructor
public class OrderInnerController {

    private final OrderService orderService;

    @GetMapping("/{orderId}")
    public OrderDTO getOrderById(@PathVariable Long orderId) {
        Order order = orderService.getById(orderId);
        if (order == null) {
            return null;
        }
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setUserId(order.getUserId());
        dto.setStatus(order.getStatus());
        return dto;
    }
}