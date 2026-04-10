// dish-service/src/main/java/com/smartcanteen/dish/dto/DishDTO.java
package com.smartcanteen.dish.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 菜品DTO（用于服务间调用）
 */
@Data
public class DishDTO {
    private Long id;
    private String name;
    private BigDecimal price;
    private String image;
    private Integer status;
    private Integer stock;
}