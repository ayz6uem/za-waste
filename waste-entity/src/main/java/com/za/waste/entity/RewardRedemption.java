package com.za.waste.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.za.waste.common.enums.RedemptionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("reward_redemption")
@Schema(description = "积分兑换记录")
public class RewardRedemption extends BaseEntity {
    
    @Schema(description = "居民ID")
    private Long residentId;
    
    @Schema(description = "商品ID")
    private Long rewardItemId;
    
    @Schema(description = "商品名称快照")
    private String rewardItemName;
    
    @Schema(description = "商品图片快照")
    private String rewardItemImage;
    
    @Schema(description = "兑换数量")
    private Integer quantity;
    
    @Schema(description = "消耗积分")
    private Integer pointsCost;
    
    @Schema(description = "兑换状态")
    private RedemptionStatus status;
    
    @Schema(description = "收货地址")
    private String deliveryAddress;
    
    @Schema(description = "联系人")
    private String contactPerson;
    
    @Schema(description = "联系电话")
    private String contactPhone;
    
    @Schema(description = "备注")
    private String remark;
    
    @Schema(description = "兑换时间")
    private LocalDateTime redeemedAt;
    
    @Schema(description = "确认时间")
    private LocalDateTime confirmedAt;
    
    @Schema(description = "送达时间")
    private LocalDateTime deliveredAt;
    
    @Schema(description = "取消时间")
    private LocalDateTime cancelledAt;
    
    @Schema(description = "取消原因")
    private String cancelReason;
}
