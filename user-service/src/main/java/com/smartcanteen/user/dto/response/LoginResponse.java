package com.smartcanteen.user.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * 登录响应
 */
@Data
@Builder
public class LoginResponse {

    /**
     * 用户ID
     */
    private Integer userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 用户类型
     */
    private String userType;

    /**
     * token
     */
    private String token;

    /**
     * token过期时间（毫秒）
     */
    private Long expireIn;
}