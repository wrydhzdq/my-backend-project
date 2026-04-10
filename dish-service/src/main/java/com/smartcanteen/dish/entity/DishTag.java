package com.smartcanteen.dish.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 菜品标签实体
 */
@Data
@TableName("dish_tag")
public class DishTag {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String color;

    private Integer sort;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}