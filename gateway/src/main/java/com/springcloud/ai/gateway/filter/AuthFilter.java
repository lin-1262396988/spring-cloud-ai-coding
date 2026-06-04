package com.springcloud.ai.gateway.filter;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.springcloud.ai.common.constant.SecurityConstants;
import com.springcloud.ai.common.result.Result;
import com.springcloud.ai.common.result.ResultCode;
import com.springcloud.ai.common.util.JwtUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Component
public class AuthFilter implements GlobalFilter, Ordered {

    private static final List<String> WHITE_LIST = Arrays.asList(
            SecurityConstants.LOGIN_URL,
            SecurityConstants.REGISTER_URL
    );

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (isWhiteList(path)) {
            return chain.filter(exchange);
        }

        String token = request.getHeaders().getFirst(SecurityConstants.TOKEN_HEADER);
        if (StrUtil.isNotBlank(token) && token.startsWith(SecurityConstants.TOKEN_PREFIX)) {
            token = token.substring(SecurityConstants.TOKEN_PREFIX.length());
        }

        if (StrUtil.isBlank(token)) {
            return buildErrorResponse(exchange, ResultCode.UNAUTHORIZED);
        }

        if (!JwtUtil.validateToken(token)) {
            if (JwtUtil.isTokenExpired(token)) {
                return buildErrorResponse(exchange, ResultCode.TOKEN_EXPIRED);
            }
            return buildErrorResponse(exchange, ResultCode.TOKEN_INVALID);
        }

        String username = JwtUtil.getUsernameFromToken(token);
        if (StrUtil.isBlank(username)) {
            return buildErrorResponse(exchange, ResultCode.TOKEN_INVALID);
        }

        ServerHttpRequest newRequest = request.mutate()
                .header("X-User-Name", username)
                .build();

        return chain.filter(exchange.mutate().request(newRequest).build());
    }

    private boolean isWhiteList(String path) {
        for (String whitePath : WHITE_LIST) {
            if (path.contains(whitePath.substring(whitePath.lastIndexOf("/")))) {
                return true;
            }
        }
        return false;
    }

    private Mono<Void> buildErrorResponse(ServerWebExchange exchange, ResultCode resultCode) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.OK);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Result<?> result = Result.fail(resultCode.getCode(), resultCode.getMessage());
        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(result);
        } catch (JsonProcessingException e) {
            bytes = "{\"code\":500,\"message\":\"系统错误\"}".getBytes(StandardCharsets.UTF_8);
        }

        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }

}
