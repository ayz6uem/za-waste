package com.za.waste.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.za.waste.common.enums.TaskStatus;
import com.za.waste.common.enums.TimeSlot;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supervision_task")
@Schema(description = "督导员排班任务")
public class SupervisionTask extends BaseEntity {
    
    @Schema(description = "督导员ID")
    private Long supervisorId;
    
    @Schema(description = "督导员姓名")
    private String supervisorName;
    
    @Schema(description = "社区ID")
    private Long communityId;
    
    @Schema(description = "日期")
    private LocalDate date;
    
    @Schema(description = "时间段")
    private TimeSlot timeSlot;
    
    @Schema(description = "地点")
    private String location;
    
    @Schema(description = "任务状态")
    private TaskStatus status;
    
    @Schema(description = "开始时间")
    private LocalDateTime startTime;
    
    @Schema(description = "结束时间")
    private LocalDateTime endTime;
    
    @Schema(description = "完成备注")
    private String completionNote;
}
