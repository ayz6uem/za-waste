package com.za.waste.common.result;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResultTest {
    
    @Test
    @DisplayName("测试成功响应 - 无数据")
    void testSuccessNoData() {
        Result<Void> result = Result.success();
        
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertNull(result.getData());
        assertNotNull(result.getTimestamp());
    }
    
    @Test
    @DisplayName("测试成功响应 - 带数据")
    void testSuccessWithData() {
        String testData = "test data";
        Result<String> result = Result.success(testData);
        
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertEquals(testData, result.getData());
        assertNotNull(result.getTimestamp());
    }
    
    @Test
    @DisplayName("测试成功响应 - 带消息和数据")
    void testSuccessWithMessageAndData() {
        String testData = "test data";
        String message = "自定义成功消息";
        Result<String> result = Result.success(message, testData);
        
        assertEquals(200, result.getCode());
        assertEquals(message, result.getMessage());
        assertEquals(testData, result.getData());
    }
    
    @Test
    @DisplayName("测试错误响应 - 默认错误码")
    void testErrorDefaultCode() {
        String message = "操作失败";
        Result<Void> result = Result.error(message);
        
        assertEquals(500, result.getCode());
        assertEquals(message, result.getMessage());
        assertNull(result.getData());
    }
    
    @Test
    @DisplayName("测试错误响应 - 自定义错误码")
    void testErrorCustomCode() {
        int code = 400;
        String message = "参数错误";
        Result<Void> result = Result.error(code, message);
        
        assertEquals(code, result.getCode());
        assertEquals(message, result.getMessage());
    }
    
    @Test
    @DisplayName("测试错误响应 - BusinessCode")
    void testErrorBusinessCode() {
        Result<Void> result = Result.error(BusinessCode.RESIDENT_NOT_FOUND);
        
        assertEquals(BusinessCode.RESIDENT_NOT_FOUND.getCode(), result.getCode());
        assertEquals(BusinessCode.RESIDENT_NOT_FOUND.getMessage(), result.getMessage());
    }
    
    @Test
    @DisplayName("测试BusinessCode值")
    void testBusinessCodeValues() {
        assertEquals(200, BusinessCode.SUCCESS.getCode());
        assertEquals("操作成功", BusinessCode.SUCCESS.getMessage());
        
        assertEquals(10001, BusinessCode.RESIDENT_NOT_FOUND.getCode());
        assertEquals("居民不存在", BusinessCode.RESIDENT_NOT_FOUND.getMessage());
        
        assertEquals(10003, BusinessCode.POINTS_INSUFFICIENT.getCode());
        assertEquals("积分不足", BusinessCode.POINTS_INSUFFICIENT.getMessage());
    }
    
    @Test
    @DisplayName("测试PageResult")
    void testPageResult() {
        java.util.List<String> records = java.util.Arrays.asList("item1", "item2", "item3");
        long total = 100;
        long current = 2;
        long size = 10;
        
        PageResult<String> pageResult = PageResult.of(records, total, current, size);
        
        assertEquals(records, pageResult.getRecords());
        assertEquals(total, pageResult.getTotal());
        assertEquals(current, pageResult.getCurrent());
        assertEquals(size, pageResult.getSize());
        assertEquals(10, pageResult.getPages());
    }
}
