// user-service/src/main/java/com/smartcanteen/user/dto/UserDTO.java
package com.smartcanteen.user.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 用户DTO（用于服务间调用）
 */
@Data
public class UserDTO {
    private Long id;
    private String username;
    private String realName;
    private BigDecimal balance;
    private Integer status;
}