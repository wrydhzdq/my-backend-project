package com.smartcanteen.dish.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品口味实体
 */
@Data
@TableName("dish_flavor")
public class DishFlavor {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long dishId;

    private String name;

    private BigDecimal priceAdjust;

    private Integer stock;

    private Integer sort;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}