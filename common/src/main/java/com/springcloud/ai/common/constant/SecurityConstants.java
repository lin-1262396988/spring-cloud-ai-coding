package com.springcloud.ai.common.constant;

public class SecurityConstants {

    public static final String TOKEN_HEADER = "Authorization";

    public static final String TOKEN_PREFIX = "Bearer ";

    public static final String JWT_SECRET = "spring-cloud-ai-coding-secret-key-2024";

    public static final long JWT_EXPIRATION = 24 * 60 * 60 * 1000;

    public static final String LOGIN_URL = "/api/system/auth/login";

    public static final String REGISTER_URL = "/api/system/auth/register";

}
