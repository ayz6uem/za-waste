package com.za.waste.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.za.waste.entity.Resident;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Optional;

@Mapper
public interface ResidentMapper extends BaseMapper<Resident> {
    
    @Select("SELECT * FROM resident WHERE phone = #{phone} AND deleted = 0")
    Optional<Resident> findByPhone(@Param("phone") String phone);
    
    @Select("SELECT * FROM resident WHERE household_id = #{householdId} AND deleted = 0")
    Optional<Resident> findByHouseholdId(@Param("householdId") String householdId);
    
    @Update("UPDATE resident SET points_balance = points_balance + #{points}, " +
            "total_points_earned = total_points_earned + #{points} " +
            "WHERE id = #{id} AND deleted = 0")
    int addPoints(@Param("id") Long id, @Param("points") int points);
    
    @Update("UPDATE resident SET points_balance = points_balance - #{points}, " +
            "total_points_used = total_points_used + #{points} " +
            "WHERE id = #{id} AND points_balance >= #{points} AND deleted = 0")
    int deductPoints(@Param("id") Long id, @Param("points") int points);
    
    @Update("UPDATE resident SET level = #{level} WHERE id = #{id} AND deleted = 0")
    int updateLevel(@Param("id") Long id, @Param("level") String level);
    
    @Select("SELECT COALESCE(SUM(points), 0) FROM points_record " +
            "WHERE resident_id = #{residentId} AND type = 'EARNED' " +
            "AND DATE(created_at) = CURDATE() AND deleted = 0")
    int getTodayEarnedPoints(@Param("residentId") Long residentId);
    
    @Select("SELECT COALESCE(SUM(points), 0) FROM points_record " +
            "WHERE resident_id = #{residentId} AND type = 'EARNED' " +
            "AND expires_at < DATE_ADD(NOW(), INTERVAL 30 DAY) AND expired = 0 AND deleted = 0")
    int getExpiringPoints(@Param("residentId") Long residentId);
}
