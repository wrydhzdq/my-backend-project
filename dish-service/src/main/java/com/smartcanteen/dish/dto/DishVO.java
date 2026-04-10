package com.smartcanteen.dish.dto;

import com.smartcanteen.dish.entity.DishFlavor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 菜品视图对象（返回给前端）
 * VO = 前端想看什么，我就给什么
 */
@Data
public class DishVO {

    private Long id;
    private Long categoryId;
    private String categoryName;  // 分类名称
    private String name;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String image;
    private String description;
    private Integer calories;
    private Integer status;
    private Integer stock;
    private Integer sales;
    private List<String> tags;  // 标签列表
    private List<DishFlavor> flavors;  // 口味列表
}