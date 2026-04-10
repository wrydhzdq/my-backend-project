package com.smartcanteen.user.common;

import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
public enum ErrorCode {
    // 通用错误码 1xxx
    SUCCESS(200, "成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或token已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    SYSTEM_ERROR(500, "系统内部错误"),

    // 用户相关错误码 2xxx
    USER_NOT_EXIST(2001, "用户不存在"),
    USER_PASSWORD_ERROR(2002, "密码错误"),
    USER_DISABLED(2003, "账号已被禁用"),
    USER_EXIST(2004, "用户已存在"),
    USERNAME_OR_PASSWORD_ERROR(2005, "用户名或密码错误"),
    USER_LOGOUT_SUCCESS(2006, "退出成功"),

    // Token相关错误码 3xxx
    TOKEN_INVALID(3001, "token无效"),
    TOKEN_EXPIRED(3002, "token已过期"),
    TOKEN_MISSING(3003, "token缺失");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}