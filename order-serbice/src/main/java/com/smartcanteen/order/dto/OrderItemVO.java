package com.smartcanteen.order.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemVO {
    private Long dishId;
    private String dishName;
    private String dishImage;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
    private String flavor;
}