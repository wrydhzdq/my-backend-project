package com.smartcanteen.dish.service.serviceimpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcanteen.dish.entity.DishTag;
import com.smartcanteen.dish.mapper.DishTagMapper;
import com.smartcanteen.dish.service.DishTagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DishTagServiceImpl extends ServiceImpl<DishTagMapper, DishTag>
        implements DishTagService {

    @Override
    public List<DishTag> getAllEnabledTags() {
        LambdaQueryWrapper<DishTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(DishTag::getSort);
        return this.list(wrapper);
    }
}