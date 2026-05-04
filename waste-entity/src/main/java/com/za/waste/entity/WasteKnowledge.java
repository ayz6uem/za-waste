package com.za.waste.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.za.waste.entity.handler.StringListTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(autoResultMap = true)
@Schema(description = "垃圾分类知识")
public class WasteKnowledge extends BaseEntity {
    
    @Schema(description = "分类ID")
    private Long categoryId;
    
    @Schema(description = "物品名称")
    private String itemName;
    
    @Schema(description = "正确分类名称")
    private String correctCategory;
    
    @TableField(typeHandler = StringListTypeHandler.class)
    @Schema(description = "常见分类错误")
    private List<String> commonMistakes;
    
    @Schema(description = "图片URL")
    private String imageUrl;
    
    @TableField(typeHandler = StringListTypeHandler.class)
    @Schema(description = "搜索关键词")
    private List<String> searchKeywords;
    
    @Schema(description = "投放提示")
    private String disposalTip;
    
    @Schema(description = "查看次数")
    private Integer viewCount;
    
    @Schema(description = "是否启用")
    private Boolean enabled;
}
