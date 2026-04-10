package com.smartcanteen.dish.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcanteen.dish.entity.DishTag;
import com.smartcanteen.dish.entity.DishTagRelation;
import com.smartcanteen.dish.mapper.DishTagRelationMapper;
import com.smartcanteen.dish.service.DishTagRelationService;
import com.smartcanteen.dish.service.DishTagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DishTagRelationServiceImpl extends ServiceImpl<DishTagRelationMapper, DishTagRelation>
        implements DishTagRelationService {

    private final DishTagService dishTagService;

    @Override
    public List<String> getTagsByDishId(Long dishId) {
        // 1. 查询关联关系
        LambdaQueryWrapper<DishTagRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DishTagRelation::getDishId, dishId);
        List<DishTagRelation> relations = this.list(wrapper);

        if (relations.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 获取标签ID列表
        List<Long> tagIds = relations.stream()
                .map(DishTagRelation::getTagId)
                .collect(Collectors.toList());

        // 3. 查询标签名称
        List<DishTag> tags = dishTagService.listByIds(tagIds);

        // 4. 返回标签名称列表
        return tags.stream()
                .map(DishTag::getName)
                .collect(Collectors.toList());
    }

    @Override
    public Map<Long, List<String>> getTagsByDishIds(List<Long> dishIds) {
        if (dishIds == null || dishIds.isEmpty()) {
            return Map.of();
        }

        // 1. 查询所有关联关系
        LambdaQueryWrapper<DishTagRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(DishTagRelation::getDishId, dishIds);
        List<DishTagRelation> relations = this.list(wrapper);

        if (relations.isEmpty()) {
            return Map.of();
        }

        // 2. 获取所有标签ID
        List<Long> tagIds = relations.stream()
                .map(DishTagRelation::getTagId)
                .distinct()
                .collect(Collectors.toList());

        // 3. 查询所有标签
        List<DishTag> tags = dishTagService.listByIds(tagIds);
        Map<Long, String> tagNameMap = tags.stream()
                .collect(Collectors.toMap(DishTag::getId, DishTag::getName));

        // 4. 按 dishId 分组，返回标签名称列表
        return relations.stream()
                .collect(Collectors.groupingBy(
                        DishTagRelation::getDishId,
                        Collectors.mapping(
                                r -> tagNameMap.getOrDefault(r.getTagId(), ""),
                                Collectors.toList()
                        )
                ));
    }
}