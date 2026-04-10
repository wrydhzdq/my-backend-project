package com.smartcanteen.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 网关服务启动类
 *
 * @author [你的名字]
 * @date 2024-01-xx
 */
@SpringBootApplication
@EnableDiscoveryClient
//注册自己：把自己的 IP、端口、服务名注册到 Nacos
//发现别人：从 Nacos 获取其他服务的地址（比如 user-service）
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}