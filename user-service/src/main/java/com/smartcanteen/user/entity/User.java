package com.smartcanteen.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
//这个注解是方便mapper层通过泛型传入的实体类找表
@TableName("user")
public class User {
    //用户id(主键,自增)
    @TableId(type = IdType.AUTO)
    private Integer id;

    //用户名(唯一)
    private String username;

    //密码(BCrypt加密)
    private String password;

    //真实姓名
    private String realName;

    //手机号
    private String phone;

    //身份证号
    private String idCard;

    //用户类型 1-学生 2-教职工 3-管理员
    private String userType;

    //工号(教职工专用)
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
     * 状态：0-禁用，1-正常
     */
    private Integer status;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 最后登录IP
     */
    private String lastLoginIp;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    private Integer deleted;

}
