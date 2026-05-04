package com.za.waste.service;

import com.za.waste.common.util.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {
    
    private String validToken;
    private Long userId = 1L;
    private String username = "test_user";
    private String role = "ROLE_RESIDENT";
    
    @BeforeEach
    void setUp() {
        validToken = JwtUtils.generateToken(userId, username, role);
    }
    
    @Test
    @DisplayName("测试Token生成")
    void testGenerateToken() {
        assertNotNull(validToken);
        assertFalse(validToken.isEmpty());
    }
    
    @Test
    @DisplayName("测试Token验证")
    void testValidateToken() {
        assertTrue(JwtUtils.validateToken(validToken));
        assertFalse(JwtUtils.validateToken("invalid_token"));
        assertFalse(JwtUtils.validateToken(null));
    }
    
    @Test
    @DisplayName("测试解析用户ID")
    void testGetUserId() {
        Long parsedUserId = JwtUtils.getUserId(validToken);
        assertEquals(userId, parsedUserId);
    }
    
    @Test
    @DisplayName("测试解析用户名")
    void testGetUsername() {
        String parsedUsername = JwtUtils.getUsername(validToken);
        assertEquals(username, parsedUsername);
    }
    
    @Test
    @DisplayName("测试解析角色")
    void testGetRole() {
        String parsedRole = JwtUtils.getRole(validToken);
        assertEquals(role, parsedRole);
    }
    
    @Test
    @DisplayName("测试解析过期时间")
    void testGetExpiration() {
        assertNotNull(JwtUtils.getExpiration(validToken));
    }
    
    @Test
    @DisplayName("测试无效Token解析")
    void testParseInvalidToken() {
        assertNull(JwtUtils.getUserId("invalid_token"));
        assertNull(JwtUtils.getUsername("invalid_token"));
        assertNull(JwtUtils.getRole("invalid_token"));
        assertNull(JwtUtils.getExpiration("invalid_token"));
    }
    
    @Test
    @DisplayName("测试不同角色Token")
    void testDifferentRoleTokens() {
        String supervisorToken = JwtUtils.generateToken(2L, "supervisor", "ROLE_SUPERVISOR");
        String adminToken = JwtUtils.generateToken(3L, "admin", "ROLE_ADMIN");
        
        assertTrue(JwtUtils.validateToken(supervisorToken));
        assertTrue(JwtUtils.validateToken(adminToken));
        
        assertEquals("ROLE_SUPERVISOR", JwtUtils.getRole(supervisorToken));
        assertEquals("ROLE_ADMIN", JwtUtils.getRole(adminToken));
    }
}
