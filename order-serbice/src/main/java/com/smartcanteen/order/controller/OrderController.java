package com.smartcanteen.order.controller;

import com.smartcanteen.order.common.Result;
import com.smartcanteen.order.dto.CreateOrderRequest;
import com.smartcanteen.order.dto.OrderVO;
import com.smartcanteen.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public Result<OrderVO> createOrder(@Valid @RequestBody CreateOrderRequest request,
                                       @RequestHeader("X-User-Id") Long userId) {
        OrderVO order = orderService.createOrder(request, userId);
        return Result.success("创建订单成功", order);
    }

    @PutMapping("/{orderId}/pay")
    public Result<Void> payOrder(@PathVariable Long orderId,
                                 @RequestHeader("X-User-Id") Long userId) {
        orderService.payOrder(orderId, userId);
        return Result.success("支付成功", null);
    }

    @PutMapping("/{orderId}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long orderId,
                                    @RequestHeader("X-User-Id") Long userId) {
        orderService.cancelOrder(orderId, userId);
        return Result.success("取消成功", null);
    }

    @PutMapping("/{orderId}/pickup")
    public Result<Void> pickupOrder(@PathVariable Long orderId,
                                    @RequestHeader("X-User-Id") Long userId) {
        orderService.pickupOrder(orderId, userId);
        return Result.success("取餐成功", null);
    }

    @GetMapping("/{orderId}")
    public Result<OrderVO> getOrderDetail(@PathVariable Long orderId,
                                          @RequestHeader("X-User-Id") Long userId) {
        OrderVO order = orderService.getOrderDetail(orderId, userId);
        return Result.success(order);
    }

    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("order-service is running");
    }
}