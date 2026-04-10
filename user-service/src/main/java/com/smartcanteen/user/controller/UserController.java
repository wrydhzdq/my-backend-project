package com.smartcanteen.user.controller;

import com.smartcanteen.user.common.ErrorCode;
import com.smartcanteen.user.common.Result;
import com.smartcanteen.user.dto.request.LoginRequest;
import com.smartcanteen.user.dto.request.RegisterRequest;
import com.smartcanteen.user.dto.response.LoginResponse;
import com.smartcanteen.user.dto.response.UserInfoResponse;
import com.smartcanteen.user.exception.BusinessException;
import com.smartcanteen.user.service.UserService;
import com.smartcanteen.user.utils.JwtUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 *
 * @author [你的名字]
 * @date 2024-01-xx
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
//@RequiredArgsConstructor 帮你自动写了带参构造方法,构造器注入
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtUtils jwtUtils;

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 登录响应
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("接收到登录请求: {}", request.getUsername());
        LoginResponse response = userService.login(request);
        return Result.success(response,"登录成功");
    }

    /**
     * 用户注册
     *
     * @param request 注册请求
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<UserInfoResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("接收到注册请求: {}", request.getUsername());
        UserInfoResponse response = userService.register(request);
        return Result.success( response,"注册成功");
    }

    /**
     * 获取当前登录用户信息
     *
     * @param token token（从Header中获取）
     * @return 用户信息
     */
    @GetMapping("/info")
    public Result<UserInfoResponse> getUserInfo(@RequestHeader("Authorization") String token) {
        log.info("获取用户信息");

        // 1. 验证token
        if (token == null || !token.startsWith("Bearer ")) {
            throw new BusinessException(ErrorCode.TOKEN_MISSING);
        }

        // 2. 去除Bearer前缀
        String jwtToken = token.substring(7);

        // 3. 验证token有效性
        if (!jwtUtils.validateToken(jwtToken)) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        // 4. 从token中获取用户ID
        Long userId = jwtUtils.getUserIdFromToken(jwtToken);
        if (userId == null) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        // 5. 查询用户信息
        UserInfoResponse response = userService.getUserInfo(userId);
        return Result.success(response);
    }

    /**
     * 退出登录
     *
     * @param token token
     * @return 退出结果
     */
    @PostMapping("/logout")
    public Result<String> logout(@RequestHeader("Authorization") String token) {
        log.info("退出登录");

        if (token != null && token.startsWith("Bearer ")) {
            String jwtToken = token.substring(7);
            userService.logout(jwtToken);
        }

        return Result.success(ErrorCode.USER_LOGOUT_SUCCESS.getMessage(), null);
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("user-service is running");
    }
}