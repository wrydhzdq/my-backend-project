package com.smartcanteen.dish.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcanteen.dish.entity.DishFlavor;
import com.smartcanteen.dish.mapper.DishFlavorMapper;
import com.smartcanteen.dish.service.DishFlavorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DishFlavorServiceImpl extends ServiceImpl<DishFlavorMapper, DishFlavor>
        implements DishFlavorService {

    @Override
    public List<DishFlavor> listByDishId(Long dishId) {
        LambdaQueryWrapper<DishFlavor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DishFlavor::getDishId, dishId)
                .orderByAsc(DishFlavor::getSort);
        return this.list(wrapper);
    }

    @Override
    public Map<Long, List<DishFlavor>> listByDishIds(List<Long> dishIds) {
        if (dishIds == null || dishIds.isEmpty()) {
            return Map.of();
        }

        LambdaQueryWrapper<DishFlavor> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(DishFlavor::getDishId, dishIds)
                .orderByAsc(DishFlavor::getSort);

        List<DishFlavor> flavors = this.list(wrapper);

        // 按 dishId 分组
        return flavors.stream()
                .collect(Collectors.groupingBy(DishFlavor::getDishId));
    }
}