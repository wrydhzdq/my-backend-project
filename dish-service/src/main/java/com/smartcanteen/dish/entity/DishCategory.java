package com.smartcanteen.dish.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 菜品分类实体
 */
@Data
//用来告诉框架：这个实体类对应数据库里的哪张表。
@TableName("dish_category")
public class DishCategory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Integer sort;

    private Integer status;

    //告诉框架这个值自动填充,通过一个配置类实现,得自己写
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    //@TableLogic 只能用在逻辑删除字段上,调用delete方法,自动将deleted改成1
    @TableLogic
    private Integer deleted;
}