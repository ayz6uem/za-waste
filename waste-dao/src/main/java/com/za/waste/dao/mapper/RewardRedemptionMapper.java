package com.za.waste.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.za.waste.entity.RewardRedemption;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RewardRedemptionMapper extends BaseMapper<RewardRedemption> {
    
    @Select("SELECT * FROM reward_redemption " +
            "WHERE resident_id = #{residentId} AND deleted = 0 " +
            "ORDER BY redeemed_at DESC LIMIT #{limit}")
    List<RewardRedemption> findByResidentId(@Param("residentId") Long residentId, @Param("limit") int limit);
    
    @Select("SELECT * FROM reward_redemption " +
            "WHERE status = #{status} AND deleted = 0 " +
            "ORDER BY redeemed_at ASC")
    List<RewardRedemption> findByStatus(@Param("status") String status);
    
    @Select("SELECT resident_id, SUM(points_cost) as total_points " +
            "FROM reward_redemption " +
            "WHERE created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY) AND status != 'CANCELLED' AND deleted = 0 " +
            "GROUP BY resident_id " +
            "ORDER BY total_points DESC LIMIT 10")
    List<RedemptionRanking> findTopRedemptions();
    
    interface RedemptionRanking {
        Long getResidentId();
        Integer getTotalPoints();
    }
}
