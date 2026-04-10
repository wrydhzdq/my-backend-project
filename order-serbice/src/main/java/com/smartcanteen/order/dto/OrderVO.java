package com.smartcanteen.order.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long userId;
    private String userName;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal paidAmount;
    private Integer status;
    private String statusDesc;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime paymentTime;
    private LocalDateTime pickupTime;
    private List<OrderItemVO> items;
}