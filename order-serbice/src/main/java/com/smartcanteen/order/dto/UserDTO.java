package com.smartcanteen.order.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String realName;
    private BigDecimal balance;
    private Integer status;
}