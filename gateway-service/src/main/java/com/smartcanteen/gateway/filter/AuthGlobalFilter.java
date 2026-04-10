package com.smartcanteen.gateway.filter;

import com.smartcanteen.gateway.config.AuthWhitelistConfig;
import com.smartcanteen.gateway.config.JwtConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 全局鉴权过滤器
 * 验证所有请求的token，白名单路径除外
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtConfig jwtConfig;
    private final AuthWhitelistConfig authWhitelistConfig;
    //Spring框架提供的路径匹配工具类 判断路径符不符合规则的"裁判"
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    //exchange 是装着请求的包裹，这些方法就是打开包裹、查看各种信息的工具。chain.filter() 是把包裹放到传送带上继续走。
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        String path = request.getURI().getPath();

        // 1. 检查是否是白名单路径
        if (isWhitelist(path)) {
            log.debug("白名单路径，放行: {}", path);
            return chain.filter(exchange);
        }

        // 2. 获取token
        String token = extractToken(request);
        if (!StringUtils.hasText(token)) {
            log.warn("未提供token，拒绝访问: {}", path);
            return unauthorized(response, "未登录，请先登录");
        }

        // 3. 验证token
        Claims claims = validateToken(token);
        if (claims == null) {
            log.warn("token无效或已过期: {}", path);
            return unauthorized(response, "token无效或已过期，请重新登录");
        }

        // 4. token有效，将用户信息添加到请求头中，传递给下游服务
        Long userId = claims.get("userId", Long.class);
        String username = claims.getSubject();
        Integer userType = claims.get("userType", Integer.class);

        log.debug("token验证成功: userId={}, username={}, path={}", userId, username, path);

        ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-User-Id", String.valueOf(userId))
                .header("X-Username", username)
                .header("X-User-Type", String.valueOf(userType))
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    /**
     * 检查路径是否在白名单中
     */
    private boolean isWhitelist(String path) {
        List<String> whitelist = authWhitelistConfig.getWhitelist();
        if (whitelist == null || whitelist.isEmpty()) {
            return false;
        }

        return whitelist.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    /**
     * 从请求头中提取token
     */
    private String extractToken(ServerHttpRequest request) {
        List<String> headers = request.getHeaders().get("Authorization");
        if (headers == null || headers.isEmpty()) {
            return null;
        }

        String authHeader = headers.get(0);
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return null;
    }

    /**
     * 验证token
     */
    private Claims validateToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8));

            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            log.error("token验证失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 返回未授权响应
     */
    private Mono<Void> unauthorized(ServerHttpResponse response, String message) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");

        String body = String.format("{\"code\":401,\"message\":\"%s\",\"timestamp\":%d}",
                message, System.currentTimeMillis());

        DataBuffer buffer = response.bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));

        return response.writeWith(Mono.just(buffer));
    }

    @Override
    //越小越先执行
    public int getOrder() {
        // 优先级最高，先执行鉴权
        return -100;
    }
}