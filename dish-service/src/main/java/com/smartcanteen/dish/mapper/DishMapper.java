package com.smartcanteen.dish.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcanteen.dish.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface DishMapper extends BaseMapper<Dish> {

    /**
     * 扣减库存
     */
    @Update("UPDATE dish SET stock = stock - #{quantity}, sales = sales + #{quantity} WHERE id = #{dishId} AND stock >= #{quantity}")
    int decreaseStock(Long dishId, Integer quantity);

    /**
     * 增加销量
     */
    @Update("UPDATE dish SET sales = sales + #{quantity} WHERE id = #{dishId}")
    int increaseSales(Long dishId, Integer quantity);

    /**
     * 获取热门菜品（按销量排序）
     */
    @Select("SELECT * FROM dish WHERE status = 1 AND deleted = 0 ORDER BY sales DESC LIMIT #{limit}")
    List<Dish> getHotDishes(Integer limit);

    /**
     * 恢复库存（取消订单时使用）
     */
    @Update("UPDATE dish SET stock = stock + #{quantity}, sales = sales - #{quantity} WHERE id = #{dishId}")
    int increaseStock(Long dishId, Integer quantity);
}