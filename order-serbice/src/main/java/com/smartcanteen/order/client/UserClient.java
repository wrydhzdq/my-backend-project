package com.smartcanteen.order.client;

import com.smartcanteen.order.dto.UserDTO;
import com.smartcanteen.order.client.fallback.UserClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@FeignClient(name = "user-service", fallbackFactory = UserClientFallbackFactory.class)
public interface UserClient {

    @GetMapping("/api/user/inner/{userId}")
    UserDTO getUserById(@PathVariable("userId") Long userId);

    @PutMapping("/api/user/inner/{userId}/balance/deduct")
    boolean deductBalance(@PathVariable("userId") Long userId,
                          @RequestParam("amount") BigDecimal amount);
}