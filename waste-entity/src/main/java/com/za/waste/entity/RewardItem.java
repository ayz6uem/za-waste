package com.za.waste.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.za.waste.common.enums.RewardCategory;
import com.za.waste.common.enums.RewardStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("reward_item")
@Schema(description = "积分商城商品")
public class RewardItem extends BaseEntity {
    
    @Schema(description = "商品名称")
    private String name;
    
    @Schema(description = "商品描述")
    private String description;
    
    @Schema(description = "商品图片URL")
    private String image;
    
    @Schema(description = "兑换所需积分")
    private Integer pointsCost;
    
    @Schema(description = "库存数量")
    private Integer stock;
    
    @Schema(description = "商品分类")
    private RewardCategory category;
    
    @Schema(description = "商品状态")
    private RewardStatus status;
    
    @Schema(description = "有效期截止时间")
    private LocalDateTime expiresAt;
    
    @Schema(description = "排序")
    private Integer sortOrder;
    
    @Schema(description = "兑换次数限制（每人）")
    private Integer limitPerPerson;
    
    @Schema(description = "累计兑换次数")
    private Integer totalRedeemed;
}
