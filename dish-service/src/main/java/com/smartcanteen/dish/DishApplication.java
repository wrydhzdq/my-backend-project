package com.smartcanteen.dish;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 餐品服务启动类
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableCaching  // 启用缓存 具体用什么缓存（Redis、Caffeine、内存等）需要另外配置。
@MapperScan("com.smartcanteen.dish.mapper")
public class DishApplication {
    public static void main(String[] args) {
        SpringApplication.run(DishApplication.class, args);
    }
}