package com.smartcanteen.queue.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QueueRequest {
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    private Long userId;
    private String userName;
}