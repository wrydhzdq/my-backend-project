package com.smartcanteen.dish.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Entity（实体类）
 * 作用：对应数据库表，用于 MyBatis-Plus 的 ORM 映射。
 *
 * DTO（数据传输对象）
 * 作用：接收前端传递的数据，用于接口入参。
 *
 * VO（视图对象）
 * 作用：返回给前端的数据结构，用于接口出参。
 *
 * BO（业务对象）
 * 作用：在 Service 层内部传递数据，封装业务逻辑需要的多个数据。
 */


/**
 * 菜品查询条件
 */
@Data
public class DishQueryDTO {

    private Long categoryId;  // 分类ID
    private String keyword;   // 关键词（菜品名称）
    private Integer status;   // 状态：0-下架，1-上架
    private BigDecimal minPrice;  // 最低价
    private BigDecimal maxPrice;  // 最高价
    private String tag;        // 标签
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}