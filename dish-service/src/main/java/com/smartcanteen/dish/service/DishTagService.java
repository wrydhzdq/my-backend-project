package com.smartcanteen.dish.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcanteen.dish.entity.DishTag;

import java.util.List;

/**
 * 菜品标签服务接口
 */
public interface DishTagService extends IService<DishTag> {

    /**
     * 获取所有启用的标签
     */
    List<DishTag> getAllEnabledTags();
}