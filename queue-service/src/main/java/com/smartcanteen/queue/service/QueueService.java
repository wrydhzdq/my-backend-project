package com.smartcanteen.queue.service;

import com.smartcanteen.queue.dto.CallNumberDTO;
import com.smartcanteen.queue.dto.QueueRequest;
import com.smartcanteen.queue.dto.QueueStatusDTO;

public interface QueueService {

    QueueStatusDTO joinQueue(QueueRequest request);

    QueueStatusDTO getQueueStatus(String queueNo);

    QueueStatusDTO getQueueStatusByUser(Long userId);

    CallNumberDTO callNext();

    boolean pickup(String queueNo);

    boolean cancelQueue(String queueNo);

    Integer getWaitingCount();
}