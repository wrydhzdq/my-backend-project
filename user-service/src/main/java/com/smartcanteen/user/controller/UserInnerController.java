// user-service/src/main/java/com/smartcanteen/user/controller/UserInnerController.java
package com.smartcanteen.user.controller;

import com.smartcanteen.user.dto.UserDTO;
import com.smartcanteen.user.entity.User;
import com.smartcanteen.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/user/inner")
@RequiredArgsConstructor
public class UserInnerController {

    private final UserService userService;

    @GetMapping("/{userId}")
    public UserDTO getUserById(@PathVariable Long userId) {
        User user = userService.getById(userId);
        if (user == null) return null;

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRealName(user.getRealName());
        dto.setBalance(user.getBalance());
        dto.setStatus(user.getStatus());
        return dto;
    }

    @PutMapping("/{userId}/balance")
    public boolean deductBalance(@PathVariable Long userId, @RequestParam BigDecimal amount) {
        return userService.deductBalance(userId, amount);
    }
}