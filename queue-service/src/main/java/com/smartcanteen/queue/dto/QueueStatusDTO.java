package com.smartcanteen.queue.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QueueStatusDTO {
    private String queueNo;
    private Integer position;      // 当前排队位置（前面还有多少人）
    private Integer status;        // 0-等待中，1-已叫号，2-已取餐，3-已过号
    private String statusDesc;
    private Long estimatedTime;    // 预计等待时间（秒）
    private String callTime;       // 叫号时间
    private Integer waitingCount;  // 当前总排队人数
}