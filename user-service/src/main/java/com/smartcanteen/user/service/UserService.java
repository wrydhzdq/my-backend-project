package com.smartcanteen.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcanteen.user.dto.request.LoginRequest;
import com.smartcanteen.user.dto.request.RegisterRequest;
import com.smartcanteen.user.dto.response.LoginResponse;
import com.smartcanteen.user.dto.response.UserInfoResponse;
import com.smartcanteen.user.entity.User;

import java.math.BigDecimal;

/**
 * 用户服务接口
 *
 * @author [你的名字]
 * @date 2024-01-xx
 * 这个extends IService<User>是mybatis plus提供的,跟basemapper一样,提供了基础的crud操作
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 登录响应（包含token）
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户注册
     *
     * @param request 注册请求
     * @return 注册成功的用户信息
     */
    UserInfoResponse register(RegisterRequest request);

    /**
     * 根据ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoResponse getUserInfo(Long userId);

    /**
     * 退出登录
     */
    void logout(String token);

    // UserService.java 添加方法
    boolean deductBalance(Long userId, BigDecimal amount);


}