package com.smartcanteen.dish.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcanteen.dish.entity.DishFlavor;

import java.util.List;
import java.util.Map;

/**
 * 菜品口味服务接口
 */
public interface DishFlavorService extends IService<DishFlavor> {

    /**
     * 根据菜品ID获取口味列表
     */
    List<DishFlavor> listByDishId(Long dishId);

    /**
     * 根据多个菜品ID获取口味列表（返回Map）
     */
    Map<Long, List<DishFlavor>> listByDishIds(List<Long> dishIds);
}