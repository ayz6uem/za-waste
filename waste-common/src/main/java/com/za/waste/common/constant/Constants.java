package com.za.waste.common.constant;

import java.math.BigDecimal;

public final class Constants {
    
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 100;
    
    public static final int DAILY_POINTS_LIMIT = 100;
    
    public static final int POINTS_VALIDITY_MONTHS = 12;
    
    public static final BigDecimal DEFAULT_CATEGORY_MULTIPLIER = new BigDecimal("10");
    
    public static final String JWT_SECRET = "waste-management-jwt-secret-key-2024-very-long-secret-key-for-security";
    public static final long JWT_EXPIRATION_MS = 7 * 24 * 60 * 60 * 1000L;
    
    public static final String CACHE_KEY_KNOWLEDGE = "waste:knowledge:";
    public static final String CACHE_KEY_CATEGORY = "waste:category:";
    
    public static final String AUTH_HEADER = "Authorization";
    public static final String AUTH_PREFIX = "Bearer ";
    
    public static final String ROLE_RESIDENT = "ROLE_RESIDENT";
    public static final String ROLE_SUPERVISOR = "ROLE_SUPERVISOR";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    
    private Constants() {
    }
}
