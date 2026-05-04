package com.za.waste.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.za.waste.entity.CommunityRanking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommunityRankingMapper extends BaseMapper<CommunityRanking> {
    
    @Select("SELECT * FROM community_ranking " +
            "WHERE period = #{period} AND period_value = #{periodValue} AND deleted = 0 " +
            "ORDER BY rank ASC")
    List<CommunityRanking> findByPeriod(@Param("period") String period, @Param("periodValue") String periodValue);
    
    @Select("SELECT r.community_id, " +
            "AVG(COALESCE(res.points_balance, 0) as avg_points, " +
            "SUM(COALESCE(dr.weight, 0)) as total_weight " +
            "FROM resident res " +
            "LEFT JOIN disposal_record dr ON res.id = dr.resident_id " +
            "AND DATE(dr.created_at) BETWEEN #{startDate} AND #{endDate} " +
            "WHERE res.community_id IS NOT NULL AND res.deleted = 0 " +
            "GROUP BY res.community_id")
    List<CommunityStats> calculateCommunityStats(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    interface CommunityStats {
        Long getCommunityId();
        java.math.BigDecimal getAvgPoints();
        java.math.BigDecimal getTotalWeight();
    }
    
    @Select("SELECT cr.*, c.name as community_name " +
            "FROM community_ranking cr " +
            "JOIN community c ON cr.community_id = c.id " +
            "WHERE cr.period = #{period} AND cr.period_value = #{periodValue} AND cr.deleted = 0 " +
            "ORDER BY cr.rank ASC")
    List<CommunityRankingWithName> findRankingWithNames(@Param("period") String period, @Param("periodValue") String periodValue);
    
    interface CommunityRankingWithName {
        Long getCommunityId();
        String getCommunityName();
        java.math.BigDecimal getAvgPoints();
        java.math.BigDecimal getTotalWeight();
        Integer getRank();
    }
}
