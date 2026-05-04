package com.za.waste.entity.dto;

import com.za.waste.common.enums.DisposalMethod;
import com.za.waste.common.enums.QualityLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "投放记录请求")
public class DisposalRecordDTO implements Serializable {
    
    @NotNull(message = "居民ID不能为空")
    @Schema(description = "居民ID", required = true)
    private Long residentId;
    
    @NotNull(message = "分类ID不能为空")
    @Schema(description = "分类ID", required = true)
    private Long categoryId;
    
    @NotNull(message = "重量不能为空")
    @DecimalMin(value = "0.01", message = "重量必须大于0")
    @Schema(description = "重量(kg)", required = true)
    private BigDecimal weight;
    
    @Schema(description = "投放质量等级")
    private QualityLevel qualityLevel;
    
    @Schema(description = "投放方式")
    private DisposalMethod disposalMethod;
    
    @Schema(description = "投放照片URL")
    private String imageUrl;
    
    @Schema(description = "投放地点")
    private String location;
    
    @Schema(description = "备注")
    private String remark;
}
