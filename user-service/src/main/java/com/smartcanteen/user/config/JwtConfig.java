package com.smartcanteen.user.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")  // 从配置文件读取以 jwt 开头的配置
public class JwtConfig {
    private String secret;      // 密钥
    private Long expiration;    // 过期时间（毫秒）
}