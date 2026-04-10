package com.smartcanteen.queue.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcanteen.queue.dto.CallNumberDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class QueueWebSocketHandler extends TextWebSocketHandler {

    private static final Map<String, WebSocketSession> SESSIONS = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String sessionId = session.getId();
        SESSIONS.put(sessionId, session);
        log.info("WebSocket连接建立: sessionId={}, 当前连接数={}", sessionId, SESSIONS.size());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.info("收到消息: sessionId={}, payload={}", session.getId(), payload);

        // 处理心跳
        if ("ping".equals(payload)) {
            session.sendMessage(new TextMessage("pong"));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        SESSIONS.remove(session.getId());
        log.info("WebSocket连接关闭: sessionId={}, 剩余连接数={}", session.getId(), SESSIONS.size());
    }

    /**
     * 广播叫号信息
     */
    public void broadcastCallNumber(CallNumberDTO callNumber) {
        try {
            String message = objectMapper.writeValueAsString(Map.of(
                    "type", "CALL_NUMBER",
                    "data", callNumber,
                    "timestamp", System.currentTimeMillis()
            ));
            broadcast(message);
            log.info("广播叫号: queueNo={}", callNumber.getQueueNo());
        } catch (Exception e) {
            log.error("广播叫号失败", e);
        }
    }

    /**
     * 广播排队人数更新
     */
    public void broadcastWaitingCount(Integer count) {
        try {
            String message = objectMapper.writeValueAsString(Map.of(
                    "type", "WAITING_COUNT",
                    "data", Map.of("count", count),
                    "timestamp", System.currentTimeMillis()
            ));
            broadcast(message);
            log.info("广播排队人数: count={}", count);
        } catch (Exception e) {
            log.error("广播排队人数失败", e);
        }
    }

    private void broadcast(String message) {
        SESSIONS.values().forEach(session -> {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(message));
                } catch (IOException e) {
                    log.error("发送消息失败: sessionId={}", session.getId(), e);
                }
            }
        });
    }
}