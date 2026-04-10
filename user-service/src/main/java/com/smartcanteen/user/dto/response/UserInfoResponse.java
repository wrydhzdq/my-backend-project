package com.smartcanteen.user.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户信息响应
 */
@Data
public class UserInfoResponse {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 用户类型：1-学生，2-教职工，3-管理员
     */
    private Integer userType;

    /**
     * 用户类型名称
     */
    private String userTypeName;

    /**
     * 学号（学生）
     */
    private String studentId;

    /**
     * 工号（教职工）
     */
    private String employeeId;

    /**
     * 院系/部门
     */
    private String department;

    /**
     * 账户余额
     */
    private BigDecimal balance;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
}