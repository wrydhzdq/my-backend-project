package com.smartcanteen.queue.dto;

import lombok.Data;

@Data
public class CallNumberDTO {
    private String queueNo;
    private String orderId;
    private String userName;
    private Integer waitingCount;  // 剩余排队人数
}