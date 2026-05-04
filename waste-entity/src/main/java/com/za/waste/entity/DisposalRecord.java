package com.za.waste.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.za.waste.common.enums.DisposalMethod;
import com.za.waste.common.enums.QualityLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("disposal_record")
@Schema(description = "垃圾投放记录")
public class DisposalRecord extends BaseEntity {
    
    @Schema(description = "居民ID")
    private Long residentId;
    
    @Schema(description = "分类ID")
    private Long categoryId;
    
    @Schema(description = "重量(kg)")
    private BigDecimal weight;
    
    @Schema(description = "获得积分")
    private Integer points;
    
    @Schema(description = "督导员ID")
    private Long supervisorId;
    
    @Schema(description = "督导员姓名")
    private String supervisorName;
    
    @Schema(description = "投放方式")
    private DisposalMethod disposalMethod;
    
    @Schema(description = "投放质量")
    private QualityLevel qualityLevel;
    
    @Schema(description = "质量系数")
    private BigDecimal qualityMultiplier;
    
    @Schema(description = "投放照片URL")
    private String imageUrl;
    
    @Schema(description = "投放地点")
    private String location;
    
    @Schema(description = "备注")
    private String remark;
    
    @Schema(description = "核验时间")
    private LocalDateTime verifiedAt;
}
