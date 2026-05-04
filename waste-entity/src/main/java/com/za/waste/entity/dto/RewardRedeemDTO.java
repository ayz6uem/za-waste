package com.za.waste.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "积分兑换请求")
public class RewardRedeemDTO implements Serializable {
    
    @NotNull(message = "商品ID不能为空")
    @Schema(description = "商品ID", required = true)
    private Long rewardItemId;
    
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为1")
    @Schema(description = "数量", required = true)
    private Integer quantity;
    
    @Schema(description = "收货地址")
    private String deliveryAddress;
    
    @Schema(description = "联系人")
    private String contactPerson;
    
    @Schema(description = "联系电话")
    private String contactPhone;
    
    @Schema(description = "备注")
    private String remark;
}
