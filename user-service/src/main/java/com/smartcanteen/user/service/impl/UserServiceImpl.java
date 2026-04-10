package com.smartcanteen.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcanteen.user.common.ErrorCode;
import com.smartcanteen.user.dto.request.LoginRequest;
import com.smartcanteen.user.dto.request.RegisterRequest;
import com.smartcanteen.user.dto.response.LoginResponse;
import com.smartcanteen.user.dto.response.UserInfoResponse;
import com.smartcanteen.user.entity.User;
import com.smartcanteen.user.exception.BusinessException;
import com.smartcanteen.user.mapper.UserMapper;
import com.smartcanteen.user.service.UserService;
import com.smartcanteen.user.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务实现类
 *
 * @author [你的名字]
 * @date 2024-01-xx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtils jwtUtils;

    // 模拟黑名单token（实际应该用Redis）
    private static final Map<String, LocalDateTime> TOKEN_BLACKLIST = new HashMap<>();

    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("用户登录: {}", request.getUsername());

        // 1. 根据用户名查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User user = this.getOne(wrapper);

        // 2. 检查用户是否存在
        if (user == null) {
            throw new BusinessException(ErrorCode.USERNAME_OR_PASSWORD_ERROR);
        }

        // 3. 检查账号状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        // 4. 验证密码
        // 注意：实际应该用BCrypt验证，这里简化处理，后面会加
        if (!request.getPassword().equals(user.getPassword())) {
            throw new BusinessException(ErrorCode.USERNAME_OR_PASSWORD_ERROR);
        }

        // 5. 生成token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getUserType());

        // 6. 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        this.updateById(user);

        log.info("用户登录成功: {}", user.getUsername());

        // 7. 返回登录响应
        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .userType(user.getUserType())
                .token(token)
                .expireIn(jwtUtils.getExpiration())  // 需要添加getter
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoResponse register(RegisterRequest request) {
        log.info("用户注册: {}", request.getUsername());

        // 1. 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        if (this.count(wrapper) > 0) {
            throw new BusinessException(ErrorCode.USER_EXIST);
        }

        // 2. 根据用户类型校验参数
        if (request.getUserType() == 1) { // 学生
            if (StrUtil.isBlank(request.getStudentId())) {
                throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "学生学号不能为空");
            }
        } else if (request.getUserType() == 2) { // 教职工
            if (StrUtil.isBlank(request.getEmployeeId())) {
                throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "教职工工号不能为空");
            }
        } else {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "无效的用户类型");
        }

        // 3. 创建新用户
        User user = new User();
        BeanUtils.copyProperties(request, user);

        // 4. 设置默认值
        user.setStatus(1);  // 正常状态
        user.setBalance(BigDecimal.ZERO);  // 初始余额
        user.setAvatar("https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png");  // 默认头像

        // 5. 保存用户
        this.save(user);

        log.info("用户注册成功: {}, ID: {}", user.getUsername(), user.getId());

        // 6. 返回用户信息
        return convertToUserInfoResponse(user);
    }

    @Override
    public UserInfoResponse getUserInfo(Long userId) {
        log.info("查询用户信息: userId={}", userId);

        // 1. 查询用户
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }

        // 2. 转换为响应对象
        return convertToUserInfoResponse(user);
    }

    @Override
    public void logout(String token) {
        log.info("用户退出登录");
        // 将token加入黑名单（实际应该用Redis）
        TOKEN_BLACKLIST.put(token, LocalDateTime.now().plusHours(24));
    }

    /**
     * 检查token是否在黑名单中
     */
    public boolean isTokenBlacklisted(String token) {
        return TOKEN_BLACKLIST.containsKey(token);
    }

    // UserServiceImpl.java 实现方法
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductBalance(Long userId, BigDecimal amount) {
        log.info("扣减余额: userId={}, amount={}", userId, amount);

        // 使用乐观锁防止并发问题
        User user = this.getById(userId);
        if (user == null) {
            log.warn("用户不存在: userId={}", userId);
            return false;
        }

        if (user.getBalance().compareTo(amount) < 0) {
            log.warn("余额不足: userId={}, balance={}, need={}", userId, user.getBalance(), amount);
            return false;
        }

        // 扣减余额
        user.setBalance(user.getBalance().subtract(amount));
        return this.updateById(user);
    }

    /**
     * 将User实体转换为UserInfoResponse
     */
    private UserInfoResponse convertToUserInfoResponse(User user) {
        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);

        // 设置用户类型名称
        switch (user.getUserType()) {
            case "1":
                response.setUserTypeName("学生");
                break;
            case "2":
                response.setUserTypeName("教职工");
                break;
            case "3":
                response.setUserTypeName("管理员");
                break;
            default:
                response.setUserTypeName("未知");
        }

        return response;
    }
}