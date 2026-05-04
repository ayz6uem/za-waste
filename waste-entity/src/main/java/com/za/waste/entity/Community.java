package com.za.waste.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("community")
@Schema(description = "社区信息")
public class Community extends BaseEntity {
    
    @Schema(description = "社区名称")
    private String name;
    
    @Schema(description = "社区地址")
    private String address;
    
    @Schema(description = "楼栋数量")
    private Integer buildingCount;
    
    @Schema(description = "居民户数")
    private Integer householdCount;
    
    @Schema(description = "经度")
    private Double longitude;
    
    @Schema(description = "纬度")
    private Double latitude;
    
    @Schema(description = "联系人")
    private String contactPerson;
    
    @Schema(description = "联系电话")
    private String contactPhone;
    
    @Schema(description = "是否启用")
    private Boolean enabled;
}
