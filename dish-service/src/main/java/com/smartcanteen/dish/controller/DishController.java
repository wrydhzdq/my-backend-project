package com.smartcanteen.dish.controller;

import com.smartcanteen.dish.dto.DishQueryDTO;
import com.smartcanteen.dish.dto.DishVO;
import com.smartcanteen.dish.service.DishService;
import com.smartcanteen.dish.common.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜品控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/dish")
@RequiredArgsConstructor
public class DishController {

    private final DishService dishService;

    /**
     * 分页查询菜品
     */
    @PostMapping("/list")
    public Result<List<DishVO>> list(@RequestBody DishQueryDTO query) {
        List<DishVO> list = dishService.queryDishes(query);
        return Result.success(list);
    }

    /**
     * 获取菜品详情
     */
    @GetMapping("/{id}")
    public Result<DishVO> detail(@PathVariable Long id) {
        DishVO detail = dishService.getDishDetail(id);
        return Result.success(detail);
    }

    /**
     * 获取热门菜品
     */
    @GetMapping("/hot")
    public Result<List<DishVO>> hot(@RequestParam(defaultValue = "10") Integer limit) {
        List<DishVO> hotDishes = dishService.getHotDishes(limit);
        return Result.success(hotDishes);
    }

    /**
     * 上架菜品
     */
    @PutMapping("/{id}/up")
    public Result<Void> upShelf(@PathVariable Long id) {
        dishService.upShelf(id);
        return Result.success("上架成功", null);
    }

    /**
     * 下架菜品
     */
    @PutMapping("/{id}/down")
    public Result<Void> downShelf(@PathVariable Long id) {
        dishService.downShelf(id);
        return Result.success("下架成功", null);
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("dish-service is running");
    }
}