package com.za.waste.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.za.waste.entity.handler.StringListTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(autoResultMap = true)
@Schema(description = "垃圾分类")
public class WasteCategory extends BaseEntity {
    
    @Schema(description = "分类名称")
    private String name;
    
    @Schema(description = "标识色")
    private String color;
    
    @Schema(description = "图标")
    private String icon;
    
    @Schema(description = "描述")
    private String description;
    
    @TableField(typeHandler = StringListTypeHandler.class)
    @Schema(description = "常见物品示例")
    private List<String> examples;
    
    @Schema(description = "分类小贴士")
    private String sortingTips;
    
    @Schema(description = "积分系数（每公斤多少积分）")
    private BigDecimal pointsMultiplier;
    
    @Schema(description = "父分类ID")
    private Long parentId;
    
    @Schema(description = "排序")
    private Integer sortOrder;
    
    @Schema(description = "是否启用")
    private Boolean enabled;
}
