// dish-service/src/main/java/com/smartcanteen/dish/controller/DishInnerController.java
package com.smartcanteen.dish.controller;

import com.smartcanteen.dish.dto.DishDTO;
import com.smartcanteen.dish.entity.Dish;
import com.smartcanteen.dish.service.DishService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 服务间调用内部接口
 */
@Slf4j
@RestController
@RequestMapping("/api/dish/inner")
@RequiredArgsConstructor
public class DishInnerController {

    private final DishService dishService;

    /**
     * 根据ID获取菜品信息（供其他服务调用）
     */
    @GetMapping("/{dishId}")
    public DishDTO getDishById(@PathVariable Long dishId) {
        log.info("内部调用：获取菜品信息, dishId={}", dishId);
        Dish dish = dishService.getById(dishId);
        if (dish == null) {
            return null;
        }

        DishDTO dto = new DishDTO();
        dto.setId(dish.getId());
        dto.setName(dish.getName());
        dto.setPrice(dish.getPrice());
        dto.setImage(dish.getImage());
        dto.setStatus(dish.getStatus());
        dto.setStock(dish.getStock());
        return dto;
    }

    /**
     * 扣减库存（供其他服务调用）
     */
    @PutMapping("/{dishId}/stock/decrease")
    public boolean decreaseStock(@PathVariable Long dishId, @RequestParam Integer quantity) {
        log.info("内部调用：扣减库存, dishId={}, quantity={}", dishId, quantity);
        return dishService.decreaseStock(dishId, quantity);
    }

    /**
     * 恢复库存（供取消订单时调用）
     */
    @PutMapping("/{dishId}/stock/increase")
    public boolean increaseStock(@PathVariable Long dishId, @RequestParam Integer quantity) {
        log.info("内部调用：恢复库存, dishId={}, quantity={}", dishId, quantity);
        return dishService.increaseStock(dishId, quantity);
    }
}