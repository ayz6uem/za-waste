package com.za.waste.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.za.waste.entity.SupervisionTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface SupervisionTaskMapper extends BaseMapper<SupervisionTask> {
    
    @Select("SELECT * FROM supervision_task " +
            "WHERE supervisor_id = #{supervisorId} AND date = #{date} AND deleted = 0 " +
            "ORDER BY time_slot")
    List<SupervisionTask> findBySupervisorAndDate(@Param("supervisorId") Long supervisorId, @Param("date") LocalDate date);
    
    @Select("SELECT * FROM supervision_task " +
            "WHERE supervisor_id = #{supervisorId} AND date >= CURDATE() AND deleted = 0 " +
            "ORDER BY date, time_slot")
    List<SupervisionTask> findUpcomingBySupervisor(@Param("supervisorId") Long supervisorId);
    
    @Select("SELECT * FROM supervision_task " +
            "WHERE date = #{date} AND deleted = 0 " +
            "ORDER BY time_slot")
    List<SupervisionTask> findByDate(@Param("date") LocalDate date);
    
    @Select("SELECT * FROM supervision_task " +
            "WHERE community_id = #{communityId} AND date = #{date} AND deleted = 0 " +
            "ORDER BY time_slot")
    List<SupervisionTask> findByCommunityAndDate(@Param("communityId") Long communityId, @Param("date") LocalDate date);
}
