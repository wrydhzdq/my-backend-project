package com.smartcanteen.dish.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcanteen.dish.entity.DishCategory;
import com.smartcanteen.dish.mapper.DishCategoryMapper;
import com.smartcanteen.dish.service.DishCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DishCategoryServiceImpl extends ServiceImpl<DishCategoryMapper, DishCategory>
        implements DishCategoryService {

    @Override
    public List<DishCategory> getEnabledCategories() {
        LambdaQueryWrapper<DishCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DishCategory::getStatus, 1)
                .orderByAsc(DishCategory::getSort);
        //this.list(wrapper) 是 Service 层查列表的标准写法，框架帮你调用了 Mapper 的 selectList 方法。
        return this.list(wrapper);
    }

    @Override
    public List<DishCategory> getByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return this.listByIds(ids);
    }
}