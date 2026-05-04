package com.za.waste.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "垃圾分类搜索结果")
public class WasteSearchResultVO implements Serializable {
    
    @Schema(description = "物品名称")
    private String itemName;
    
    @Schema(description = "正确分类")
    private String correctCategory;
    
    @Schema(description = "分类ID")
    private Long categoryId;
    
    @Schema(description = "分类颜色")
    private String categoryColor;
    
    @Schema(description = "分类图标")
    private String categoryIcon;
    
    @Schema(description = "投放提示")
    private String disposalTip;
    
    @Schema(description = "常见错误")
    private List<String> commonMistakes;
    
    @Schema(description = "图片URL")
    private String imageUrl;
    
    @Schema(description = "积分系数（每公斤积分）")
    private java.math.BigDecimal pointsMultiplier;
}
