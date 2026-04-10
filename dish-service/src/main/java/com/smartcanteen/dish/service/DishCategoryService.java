package com.smartcanteen.dish.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcanteen.dish.entity.DishCategory;

import java.util.List;

/**
 * 菜品分类服务接口
 */
public interface DishCategoryService extends IService<DishCategory> {

    /**
     * 获取所有启用的分类
     */
    List<DishCategory> getEnabledCategories();

    /**
     * 根据分类ID列表获取分类
     */
    List<DishCategory> getByIds(List<Long> ids);
}