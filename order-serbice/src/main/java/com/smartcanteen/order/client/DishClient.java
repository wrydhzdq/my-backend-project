package com.smartcanteen.order.client;

import com.smartcanteen.order.dto.DishDTO;
import com.smartcanteen.order.client.fallback.DishClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "dish-service", fallbackFactory = DishClientFallbackFactory.class)
public interface DishClient {

    @GetMapping("/api/dish/inner/{dishId}")
    DishDTO getDishById(@PathVariable("dishId") Long dishId);

    @PutMapping("/api/dish/inner/{dishId}/stock/decrease")
    boolean decreaseStock(@PathVariable("dishId") Long dishId,
                          @RequestParam("quantity") Integer quantity);

    // 新增：恢复库存
    @PutMapping("/api/dish/inner/{dishId}/stock/increase")
    boolean increaseStock(@PathVariable("dishId") Long dishId,
                          @RequestParam("quantity") Integer quantity);
}