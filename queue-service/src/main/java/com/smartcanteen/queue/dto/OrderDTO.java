package com.smartcanteen.queue.dto;

import lombok.Data;

@Data
public class OrderDTO {
    private Long id;
    private String orderNo;
    private Long userId;
    private Integer status;
}