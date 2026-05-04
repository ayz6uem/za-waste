package com.za.waste.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.za.waste.entity.DisposalRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface DisposalRecordMapper extends BaseMapper<DisposalRecord> {
    
    @Select("SELECT * FROM disposal_record " +
            "WHERE resident_id = #{residentId} AND deleted = 0 " +
            "ORDER BY created_at DESC LIMIT #{limit}")
    List<DisposalRecord> findByResidentId(@Param("residentId") Long residentId, @Param("limit") int limit);
    
    @Select("SELECT * FROM disposal_record " +
            "WHERE supervisor_id = #{supervisorId} AND DATE(created_at) = CURDATE() AND deleted = 0 " +
            "ORDER BY created_at DESC")
    List<DisposalRecord> findTodayBySupervisorId(@Param("supervisorId") Long supervisorId);
    
    @Select("SELECT COALESCE(SUM(weight), 0) FROM disposal_record " +
            "WHERE created_at >= #{start} AND created_at < #{end} AND deleted = 0")
    BigDecimal sumWeightByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Select("SELECT COALESCE(SUM(points), 0) FROM disposal_record " +
            "WHERE created_at >= #{start} AND created_at < #{end} AND deleted = 0")
    int sumPointsByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Select("SELECT COUNT(*) FROM disposal_record " +
            "WHERE resident_id = #{residentId} AND DATE(created_at) = CURDATE() AND deleted = 0")
    int countTodayByResidentId(@Param("residentId") Long residentId);
    
    @Select("SELECT category_id, COALESCE(SUM(weight), 0) as total_weight " +
            "FROM disposal_record " +
            "WHERE created_at >= #{start} AND created_at < #{end} AND deleted = 0 " +
            "GROUP BY category_id")
    List<CategoryWeightStats> sumWeightByCategory(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    interface CategoryWeightStats {
        Long getCategoryId();
        BigDecimal getTotalWeight();
    }
}
