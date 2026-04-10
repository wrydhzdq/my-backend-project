package com.smartcanteen.dish.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcanteen.dish.entity.DishTagRelation;

import java.util.List;
import java.util.Map;

/**
 * 菜品标签关联服务接口
 */
public interface DishTagRelationService extends IService<DishTagRelation> {

    /**
     * 根据菜品ID获取标签名称列表
     */
    List<String> getTagsByDishId(Long dishId);

    /**
     * 根据多个菜品ID获取标签名称列表（返回Map）
     */
    Map<Long, List<String>> getTagsByDishIds(List<Long> dishIds);
}