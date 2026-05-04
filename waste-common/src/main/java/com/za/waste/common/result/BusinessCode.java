package com.za.waste.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BusinessCode {
    
    SUCCESS(200, "操作成功"),
    
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    
    INTERNAL_ERROR(500, "服务器内部错误"),
    
    RESIDENT_NOT_FOUND(10001, "居民不存在"),
    RESIDENT_ALREADY_EXISTS(10002, "居民已存在"),
    POINTS_INSUFFICIENT(10003, "积分不足"),
    POINTS_DAILY_LIMIT_EXCEEDED(10004, "今日积分已达上限"),
    
    REWARD_NOT_FOUND(10011, "商品不存在"),
    REWARD_NOT_AVAILABLE(10012, "商品不可兑换"),
    REWARD_STOCK_INSUFFICIENT(10013, "商品库存不足"),
    
    CATEGORY_NOT_FOUND(10021, "分类不存在"),
    
    SUPERVISOR_NOT_FOUND(10031, "督导员不存在"),
    
    DISPOSAL_NOT_FOUND(10041, "投放记录不存在"),
    
    REDEMPTION_NOT_FOUND(10051, "兑换记录不存在"),
    REDEMPTION_ALREADY_PROCESSED(10052, "兑换已处理，无法取消");
    
    private final Integer code;
    private final String message;
}
