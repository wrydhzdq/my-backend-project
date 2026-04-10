package com.smartcanteen.queue.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("queue_record")
public class QueueRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String queueNo;

    private Long orderId;

    private Long userId;

    private String userName;

    private Integer status;

    private LocalDateTime queueTime;

    private LocalDateTime callTime;

    private LocalDateTime pickupTime;

    private LocalDateTime expireTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}