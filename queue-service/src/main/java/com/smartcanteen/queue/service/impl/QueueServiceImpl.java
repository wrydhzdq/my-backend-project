package com.smartcanteen.queue.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcanteen.queue.client.OrderClient;
import com.smartcanteen.queue.dto.CallNumberDTO;
import com.smartcanteen.queue.dto.OrderDTO;
import com.smartcanteen.queue.dto.QueueRequest;
import com.smartcanteen.queue.dto.QueueStatusDTO;
import com.smartcanteen.queue.entity.QueueRecord;
import com.smartcanteen.queue.mapper.QueueRecordMapper;
import com.smartcanteen.queue.service.QueueService;
import com.smartcanteen.queue.utils.QueueNoGenerator;
import com.smartcanteen.queue.websocket.QueueWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class QueueServiceImpl extends ServiceImpl<QueueRecordMapper, QueueRecord> implements QueueService {

    private final QueueRecordMapper queueRecordMapper;
    private final RedisTemplate<String, String> redisTemplate;
    private final QueueWebSocketHandler webSocketHandler;
    private final OrderClient orderClient;

    @Value("${queue.prefix:A}")
    private String queuePrefix;

    @Value("${queue.timeout-minutes:5}")
    private Integer timeoutMinutes;

    @Value("${queue.max-waiting:50}")
    private Integer maxWaiting;

    private static final String QUEUE_KEY = "queue:waiting";
    private static final String QUEUE_DETAIL_KEY = "queue:detail:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public QueueStatusDTO joinQueue(QueueRequest request) {
        log.info("加入排队: orderId={}, userId={}", request.getOrderId(), request.getUserId());

        // 1. 检查是否已在排队
        QueueRecord existing = this.getOne(new LambdaQueryWrapper<QueueRecord>()
                .eq(QueueRecord::getOrderId, request.getOrderId())
                .in(QueueRecord::getStatus, 0, 1));
        if (existing != null) {
            return getQueueStatus(existing.getQueueNo());
        }

        // 2. 检查排队人数是否已满
        Long waitingCount = redisTemplate.opsForZSet().size(QUEUE_KEY);
        if (waitingCount != null && waitingCount >= maxWaiting) {
            throw new RuntimeException("排队人数已满，请稍后再试");
        }

        // 3. 验证订单
        OrderDTO order = orderClient.getOrderById(request.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单未支付，无法排队");
        }

        // 4. 生成排队号
        String queueNo = QueueNoGenerator.generate(queuePrefix);
        long timestamp = System.currentTimeMillis();

        // 5. 保存到数据库
        QueueRecord record = new QueueRecord();
        record.setQueueNo(queueNo);
        record.setOrderId(request.getOrderId());
        record.setUserId(request.getUserId());
        record.setUserName(request.getUserName());
        record.setStatus(0);
        record.setQueueTime(LocalDateTime.now());
        this.save(record);

        // 6. 保存到Redis（有序集合，按时间戳排序）
        redisTemplate.opsForZSet().add(QUEUE_KEY, queueNo, timestamp);

        // 7. 保存详情到Redis
        String detailKey = QUEUE_DETAIL_KEY + queueNo;
        redisTemplate.opsForHash().put(detailKey, "orderId", String.valueOf(request.getOrderId()));
        redisTemplate.opsForHash().put(detailKey, "userId", String.valueOf(request.getUserId()));
        redisTemplate.opsForHash().put(detailKey, "userName", request.getUserName());
        redisTemplate.expire(detailKey, 2, TimeUnit.HOURS);

        log.info("加入排队成功: queueNo={}, 当前排队人数={}", queueNo, waitingCount);

        // 8. 广播排队人数更新
        webSocketHandler.broadcastWaitingCount(getWaitingCount());

        return getQueueStatus(queueNo);
    }

    @Override
    public QueueStatusDTO getQueueStatus(String queueNo) {
        log.info("查询排队状态: queueNo={}", queueNo);

        // 1. 查询数据库
        QueueRecord record = this.getOne(new LambdaQueryWrapper<QueueRecord>()
                .eq(QueueRecord::getQueueNo, queueNo));
        if (record == null) {
            return null;
        }

        // 2. 获取排队位置（前面有多少人）
        Long rank = redisTemplate.opsForZSet().rank(QUEUE_KEY, queueNo);
        Integer position = (rank != null) ? rank.intValue() : -1;

        // 3. 获取总排队人数
        Integer waitingCount = getWaitingCount();

        // 4. 预计等待时间（按平均每单3分钟计算）
        Long estimatedTime = (position >= 0 && waitingCount > 0)
                ? (long) (position + 1) * 180 : 0L;

        // 5. 状态描述
        String statusDesc;
        switch (record.getStatus()) {
            case 0: statusDesc = "等待中"; break;
            case 1: statusDesc = "已叫号，请取餐"; break;
            case 2: statusDesc = "已取餐"; break;
            case 3: statusDesc = "已过号"; break;
            default: statusDesc = "未知";
        }

        return QueueStatusDTO.builder()
                .queueNo(queueNo)
                .position(position)
                .status(record.getStatus())
                .statusDesc(statusDesc)
                .estimatedTime(estimatedTime)
                .callTime(record.getCallTime() != null ? record.getCallTime().toString() : null)
                .waitingCount(waitingCount)
                .build();
    }

    @Override
    public QueueStatusDTO getQueueStatusByUser(Long userId) {
        QueueRecord record = this.getOne(new LambdaQueryWrapper<QueueRecord>()
                .eq(QueueRecord::getUserId, userId)
                .in(QueueRecord::getStatus, 0, 1)
                .orderByDesc(QueueRecord::getCreateTime)
                .last("LIMIT 1"));
        if (record == null) {
            return null;
        }
        return getQueueStatus(record.getQueueNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CallNumberDTO callNext() {
        log.info("叫号");

        // 1. 从Redis取出最早排队的
        Set<String> nextSet = redisTemplate.opsForZSet().popMin(QUEUE_KEY, 1);
        if (nextSet == null || nextSet.isEmpty()) {
            throw new RuntimeException("当前没有排队用户");
        }

        String queueNo = nextSet.iterator().next();
        log.info("叫号: queueNo={}", queueNo);

        // 2. 更新数据库
        QueueRecord record = this.getOne(new LambdaQueryWrapper<QueueRecord>()
                .eq(QueueRecord::getQueueNo, queueNo));
        if (record == null) {
            throw new RuntimeException("排队记录不存在");
        }

        record.setStatus(1);
        record.setCallTime(LocalDateTime.now());
        record.setExpireTime(LocalDateTime.now().plusMinutes(timeoutMinutes));
        this.updateById(record);

        // 3. 从Redis删除详情（可选）
        redisTemplate.delete(QUEUE_DETAIL_KEY + queueNo);

        // 4. 获取剩余排队人数
        Integer waitingCount = getWaitingCount();

        // 5. 通过WebSocket推送叫号
        CallNumberDTO callNumber = new CallNumberDTO();
        callNumber.setQueueNo(queueNo);
        callNumber.setOrderId(String.valueOf(record.getOrderId()));
        callNumber.setUserName(record.getUserName());
        callNumber.setWaitingCount(waitingCount);
        webSocketHandler.broadcastCallNumber(callNumber);

        // 6. 广播排队人数更新
        webSocketHandler.broadcastWaitingCount(waitingCount);

        return callNumber;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean pickup(String queueNo) {
        log.info("取餐: queueNo={}", queueNo);

        QueueRecord record = this.getOne(new LambdaQueryWrapper<QueueRecord>()
                .eq(QueueRecord::getQueueNo, queueNo));
        if (record == null) {
            throw new RuntimeException("排队记录不存在");
        }
        if (record.getStatus() != 1) {
            throw new RuntimeException("未叫号或已取餐");
        }

        record.setStatus(2);
        record.setPickupTime(LocalDateTime.now());
        this.updateById(record);

        // 广播排队人数更新
        webSocketHandler.broadcastWaitingCount(getWaitingCount());

        log.info("取餐成功: queueNo={}", queueNo);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelQueue(String queueNo) {
        log.info("取消排队: queueNo={}", queueNo);

        QueueRecord record = this.getOne(new LambdaQueryWrapper<QueueRecord>()
                .eq(QueueRecord::getQueueNo, queueNo));
        if (record == null) {
            throw new RuntimeException("排队记录不存在");
        }
        if (record.getStatus() != 0) {
            throw new RuntimeException("当前状态无法取消");
        }

        // 从Redis中移除
        redisTemplate.opsForZSet().remove(QUEUE_KEY, queueNo);

        // 更新状态
        record.setStatus(4);
        this.updateById(record);

        // 广播排队人数更新
        webSocketHandler.broadcastWaitingCount(getWaitingCount());

        log.info("取消排队成功: queueNo={}", queueNo);
        return true;
    }

    @Override
    public Integer getWaitingCount() {
        Long count = redisTemplate.opsForZSet().size(QUEUE_KEY);
        return count != null ? count.intValue() : 0;
    }
}