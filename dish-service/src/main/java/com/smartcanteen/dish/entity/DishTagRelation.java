package com.smartcanteen.dish.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 菜品标签关联实体
 */
@Data
@TableName("dish_tag_relation")
public class DishTagRelation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long dishId;

    private Long tagId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}