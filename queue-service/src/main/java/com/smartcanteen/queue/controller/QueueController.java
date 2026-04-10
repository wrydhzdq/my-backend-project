package com.smartcanteen.queue.controller;

import com.smartcanteen.queue.common.Result;
import com.smartcanteen.queue.dto.CallNumberDTO;
import com.smartcanteen.queue.dto.QueueRequest;
import com.smartcanteen.queue.dto.QueueStatusDTO;
import com.smartcanteen.queue.service.QueueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/queue")
@RequiredArgsConstructor
public class QueueController {

    private final QueueService queueService;

    /**
     * 加入排队（支付成功后调用）
     */
    @PostMapping("/join")
    public Result<QueueStatusDTO> joinQueue(@Valid @RequestBody QueueRequest request) {
        QueueStatusDTO status = queueService.joinQueue(request);
        return Result.success("加入排队成功", status);
    }

    /**
     * 查询排队状态（通过排队号）
     */
    @GetMapping("/status/{queueNo}")
    public Result<QueueStatusDTO> getQueueStatus(@PathVariable String queueNo) {
        QueueStatusDTO status = queueService.getQueueStatus(queueNo);
        return Result.success(status);
    }

    /**
     * 查询排队状态（通过用户ID）
     */
    @GetMapping("/status/user/{userId}")
    public Result<QueueStatusDTO> getQueueStatusByUser(@PathVariable Long userId) {
        QueueStatusDTO status = queueService.getQueueStatusByUser(userId);
        return Result.success(status);
    }

    /**
     * 叫号（服务员操作）
     */
    @PostMapping("/call")
    public Result<CallNumberDTO> callNext() {
        CallNumberDTO callNumber = queueService.callNext();
        return Result.success("请" + callNumber.getQueueNo() + "号取餐", callNumber);
    }

    /**
     * 取餐
     */
    @PutMapping("/pickup/{queueNo}")
    public Result<Void> pickup(@PathVariable String queueNo) {
        queueService.pickup(queueNo);
        return Result.success("取餐成功", null);
    }

    /**
     * 取消排队
     */
    @DeleteMapping("/cancel/{queueNo}")
    public Result<Void> cancelQueue(@PathVariable String queueNo) {
        queueService.cancelQueue(queueNo);
        return Result.success("取消排队成功", null);
    }

    /**
     * 获取当前排队人数
     */
    @GetMapping("/waiting/count")
    public Result<Integer> getWaitingCount() {
        return Result.success(queueService.getWaitingCount());
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("queue-service is running");
    }
}