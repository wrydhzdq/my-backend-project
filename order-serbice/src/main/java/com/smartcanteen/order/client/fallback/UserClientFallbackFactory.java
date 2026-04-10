package com.smartcanteen.order.client.fallback;

import com.smartcanteen.order.client.UserClient;
import com.smartcanteen.order.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
public class UserClientFallbackFactory implements FallbackFactory<UserClient> {

    @Override
    public UserClient create(Throwable cause) {
        log.error("UserClient调用失败: {}", cause.getMessage());
        return new UserClient() {
            @Override
            public UserDTO getUserById(Long userId) {
                log.error("获取用户信息失败，userId={}", userId);
                return null;
            }

            @Override
            public boolean deductBalance(Long userId, BigDecimal amount) {
                log.error("扣减余额失败，userId={}, amount={}", userId, amount);
                return false;
            }
        };
    }
}