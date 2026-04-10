package com.smartcanteen.dish.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcanteen.dish.dto.DishQueryDTO;
import com.smartcanteen.dish.dto.DishVO;
import com.smartcanteen.dish.entity.Dish;

import java.util.List;

public interface DishService extends IService<Dish> {

    /**
     * 分页查询菜品
     */
    List<DishVO> queryDishes(DishQueryDTO query);

    /**
     * 获取菜品详情（带口味和标签）
     */
    DishVO getDishDetail(Long dishId);

    /**
     * 获取热门菜品
     */
    List<DishVO> getHotDishes(Integer limit);

    /**
     * 扣减库存
     */
    boolean decreaseStock(Long dishId, Integer quantity);

    boolean increaseStock(Long dishId, Integer quantity);
    /**
     * 上架菜品
     */
    boolean upShelf(Long dishId);



    /**
     * 下架菜品
     */
    boolean downShelf(Long dishId);
}