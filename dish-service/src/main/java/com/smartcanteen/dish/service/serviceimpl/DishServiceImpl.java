package com.smartcanteen.dish.service.serviceimpl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcanteen.dish.dto.DishQueryDTO;
import com.smartcanteen.dish.dto.DishVO;
import com.smartcanteen.dish.entity.Dish;
import com.smartcanteen.dish.entity.DishCategory;
import com.smartcanteen.dish.entity.DishFlavor;
import com.smartcanteen.dish.entity.DishTag;
import com.smartcanteen.dish.mapper.DishMapper;
import com.smartcanteen.dish.service.DishCategoryService;
import com.smartcanteen.dish.service.DishFlavorService;
import com.smartcanteen.dish.service.DishService;
import com.smartcanteen.dish.service.DishTagRelationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.PublicKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {

    private final DishCategoryService categoryService;
    private final DishFlavorService flavorService;
    private final DishTagRelationService tagRelationService;

    private static final DishVO EMPTY_DISH = new DishVO();


    @Override
    public List<DishVO> queryDishes(DishQueryDTO query) {
        log.info("查询菜品: {}", query);

        //LambdaQueryWrapper 是 MyBatis-Plus 的条件构造器，用来拼接 SQL 的 WHERE 条件。
        //wrapper 就是"装条件的袋子"，用来告诉 MyBatis-Plus 要查什么数据。
        // 1. 你创建了一个空袋子 往袋子里放条件
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getCategoryId() != null, Dish::getCategoryId, query.getCategoryId());
        wrapper.eq(query.getStatus() != null, Dish::getStatus, query.getStatus());
        wrapper.like(query.getKeyword() != null, Dish::getName, query.getKeyword());
        wrapper.ge(query.getMinPrice() != null, Dish::getPrice, query.getMinPrice());
        wrapper.le(query.getMaxPrice() != null, Dish::getPrice, query.getMaxPrice());
        wrapper.orderByDesc(Dish::getSales);

        // 2. 分页查询
        Page<Dish> page = new Page<>(query.getPageNum(), query.getPageSize());
        //// 1. 你创建了一个空袋子 往袋子里放条件(呼应上了)
        Page<Dish> dishPage = this.page(page, wrapper);

        if (CollUtil.isEmpty(dishPage.getRecords())) {
            return new ArrayList<>();
        }

        // 3. 获取分类信息
        List<Long> categoryIds = dishPage.getRecords().stream()
                .map(Dish::getCategoryId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, DishCategory> categoryMap;
        categoryMap = categoryService.listByIds(categoryIds)
                .stream()
                .collect(Collectors.toMap(DishCategory::getId, c -> c));

        // 4. 获取所有菜品ID
        List<Long> dishIds = dishPage.getRecords().stream()
                .map(Dish::getId)
                .collect(Collectors.toList());

        // 5. 获取口味信息
        Map<Long, List<DishFlavor>> flavorMap = flavorService.listByDishIds(dishIds);

        // 6. 获取标签信息
        Map<Long, List<String>> tagMap = tagRelationService.getTagsByDishIds(dishIds);

        // 7. 组装VO
        List<DishVO> result = new ArrayList<>();
        for (Dish dish : dishPage.getRecords()) {
            DishVO vo = new DishVO();
            BeanUtil.copyProperties(dish, vo);

            DishCategory category = categoryMap.get(dish.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }

            vo.setFlavors(flavorMap.getOrDefault(dish.getId(), new ArrayList<>()));
            vo.setTags(tagMap.getOrDefault(dish.getId(), new ArrayList<>()));

            result.add(vo);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean increaseStock(Long dishId, Integer quantity) {
        log.info("恢复库存: dishId={}, quantity={}", dishId, quantity);
        int result = baseMapper.increaseStock(dishId, quantity);
        return result > 0;
    }

    @Override
    //加sync = true防止击穿,只允许一个线程访问db
    @Cacheable(value = "dish", key = "#dishId",sync = true)
    public DishVO getDishDetail(Long dishId) {
        log.info("获取菜品详情: {}", dishId);

        Dish dish = this.getById(dishId);
        if (dish == null) {
            //返回空对象,防止恶意访问造成穿透
            return EMPTY_DISH;
        }

        DishVO vo = new DishVO();
        BeanUtil.copyProperties(dish, vo);

        // 获取分类名称
        DishCategory category = categoryService.getById(dish.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }



        // 获取口味
        List<DishFlavor> flavors = flavorService.listByDishId(dishId);
        vo.setFlavors(flavors);

        // 获取标签
        List<String> tags = tagRelationService.getTagsByDishId(dishId);
        vo.setTags(tags);

        return vo;
    }

    @Override
    @Cacheable(value = "dish",key = "'top_'+#limit",sync = true)
    public List<DishVO> getHotDishes(Integer limit) {
        log.info("获取热门菜品: limit={}", limit);

        List<Dish> dishes = baseMapper.getHotDishes(limit);
        if (CollUtil.isEmpty(dishes)) {
            return new ArrayList<>();
        }

        List<DishVO> result = new ArrayList<>();
        for (Dish dish : dishes) {
            DishVO vo = new DishVO();
            BeanUtil.copyProperties(dish, vo);
            result.add(vo);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean decreaseStock(Long dishId, Integer quantity) {
        log.info("扣减库存: dishId={}, quantity={}", dishId, quantity);
        int result = baseMapper.decreaseStock(dishId, quantity);
        return result > 0;
    }

    @Override
    @CacheEvict(value = "dish", key = "#dishId")
    public boolean upShelf(Long dishId) {
        Dish dish = new Dish();
        dish.setId(dishId);
        dish.setStatus(1);
        return this.updateById(dish);
    }

    @Override
    @CacheEvict(value = "dish", key = "#dishId")
    public boolean downShelf(Long dishId) {
        Dish dish = new Dish();
        dish.setId(dishId);
        dish.setStatus(0);
        return this.updateById(dish);
    }

//redis
//问题	解决方案	代码
//    缓存穿透	缓存空对象	unless = "#result == null" 或返回 Optional
//    缓存击穿	加锁	sync = true
//    缓存雪崩	随机过期时间	自定义 CacheManager
//    一句话：
//
//    查询用 @Cacheable + sync = true
//
//    更新用 @CachePut
//
//    删除用 @CacheEvict
//
//            配置随机过期时间防止雪崩
//
//    缓存空对象防止穿透

//    public class DishService {
//
//        @Autowired
//        private DishMapper dishMapper;
//
//        // 1. 查询：用缓存，防止击穿（sync=true）
//        @Cacheable(value = "dish", key = "#id", sync = true, unless = "#result == null")
//        public Dish getById(Long id) {
//            log.info("查询数据库: id={}", id);
//            return dishMapper.selectById(id);
//        }
//
//        // 2. 列表：用缓存，防止穿透（缓存空列表）
//        @Cacheable(value = "dishList", key = "#categoryId", unless = "#result == null || #result.isEmpty()")
//        public List<Dish> getByCategory(Long categoryId) {
//            log.info("查询数据库: categoryId={}", categoryId);
//            List<Dish> list = dishMapper.selectByCategory(categoryId);
//            // 如果为空，也会缓存空列表，防止穿透
//            return list;
//        }
//
//        // 3. 热门：用缓存，防止击穿（sync=true）
//        @Cacheable(value = "hotDishes", key = "'top'", sync = true)
//        public List<Dish> getHotDishes() {
//            log.info("查询数据库: 热门菜品");
//            return dishMapper.selectHotDishes(10);
//        }
//
//        // 4. 更新：更新缓存
//        @CachePut(value = "dish", key = "#dish.id")
//        public Dish updateDish(Dish dish) {
//            log.info("更新数据库: id={}", dish.getId());
//            dishMapper.updateById(dish);
//            return dish;
//        }
//
//        // 5. 删除：清除缓存
//        @CacheEvict(value = "dish", key = "#id")
//        public void deleteDish(Long id) {
//            log.info("删除数据库: id={}", id);
//            dishMapper.deleteById(id);
//        }
//
//        // 6. 清除所有相关缓存
//        @Caching(evict = {
//                @CacheEvict(value = "dish", key = "#id"),
//                @CacheEvict(value = "dishList", allEntries = true),
//                @CacheEvict(value = "hotDishes", allEntries = true)
//        })
//        public void deleteDishAndClearCache(Long id) {
//            log.info("删除数据库: id={}", id);
//            dishMapper.deleteById(id);
//        }
//    }
}