package com.smartcanteen.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * JWT配置类
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "jwt")
//用来批量绑定配置文件中的属性到 Java 对象。它的作用就是代替一堆 @Value 注解。
public class JwtConfig {
    /**
     * 密钥
     */
    private String secret;
}