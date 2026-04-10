package com.smartcanteen.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 认证白名单配置
 */
@Data
@Component
@RefreshScope
//相当于好多个@value讲配置文件的值全弄进来
@ConfigurationProperties(prefix = "auth")
public class AuthWhitelistConfig {
    /**
     * 白名单路径列表
     */
    private List<String> whitelist;
}