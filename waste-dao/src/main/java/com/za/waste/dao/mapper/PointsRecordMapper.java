package com.za.waste.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.za.waste.entity.PointsRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface PointsRecordMapper extends BaseMapper<PointsRecord> {
    
    @Select("SELECT * FROM points_record " +
            "WHERE resident_id = #{residentId} AND deleted = 0 " +
            "ORDER BY created_at DESC LIMIT #{limit}")
    List<PointsRecord> findByResidentId(@Param("residentId") Long residentId, @Param("limit") int limit);
    
    @Select("SELECT * FROM points_record " +
            "WHERE resident_id = #{residentId} AND type = #{type} AND deleted = 0 " +
            "ORDER BY created_at DESC")
    List<PointsRecord> findByResidentIdAndType(@Param("residentId") Long residentId, @Param("type") String type);
    
    @Select("SELECT * FROM points_record " +
            "WHERE type = 'EARNED' AND expires_at <= NOW() AND expired = 0 AND deleted = 0 " +
            "ORDER BY expires_at ASC LIMIT 1000")
    List<PointsRecord> findExpiredRecords();
    
    @Update("UPDATE points_record SET expired = 1 WHERE id = #{id} AND deleted = 0")
    int markAsExpired(@Param("id") Long id);
    
    @Select("SELECT COALESCE(SUM(points), 0) FROM points_record " +
            "WHERE resident_id = #{residentId} AND type = 'EARNED' " +
            "AND expired = 0 AND deleted = 0")
    int getTotalValidPoints(@Param("residentId") Long residentId);
    
    @Select("SELECT * FROM points_record " +
            "WHERE resident_id = #{residentId} AND type = 'EARNED' " +
            "AND expired = 0 AND deleted = 0 " +
            "ORDER BY expires_at ASC")
    List<PointsRecord> findValidEarnedRecords(@Param("residentId") Long residentId);
    
    @Select("SELECT SUM(points) FROM points_record " +
            "WHERE related_id = #{relatedId} AND type = 'EARNED' AND deleted = 0")
    Integer findPointsByRelatedId(@Param("relatedId") Long relatedId);
}
