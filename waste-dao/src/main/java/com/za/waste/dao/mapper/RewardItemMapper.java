package com.za.waste.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.za.waste.entity.RewardItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Optional;

@Mapper
public interface RewardItemMapper extends BaseMapper<RewardItem> {
    
    @Select("SELECT * FROM reward_item " +
            "WHERE status = 'AVAILABLE' AND stock > 0 AND deleted = 0 " +
            "AND (expires_at IS NULL OR expires_at > NOW() " +
            "ORDER BY sort_order ASC")
    List<RewardItem> findAvailable();
    
    @Select("SELECT * FROM reward_item " +
            "WHERE category = #{category} AND status = 'AVAILABLE' AND stock > 0 AND deleted = 0 " +
            "ORDER BY sort_order ASC")
    List<RewardItem> findByCategory(@Param("category") String category);
    
    @Select("SELECT * FROM reward_item WHERE id = #{id} AND deleted = 0 FOR UPDATE")
    Optional<RewardItem> findByIdForUpdate(@Param("id") Long id);
    
    @Update("UPDATE reward_item SET stock = stock - 1, total_redeemed = total_redeemed + 1 " +
            "WHERE id = #{id} AND stock > 0 AND deleted = 0")
    int decrementStock(@Param("id") Long id);
    
    @Update("UPDATE reward_item SET stock = stock + 1, total_redeemed = total_redeemed - 1 " +
            "WHERE id = #{id} AND deleted = 0")
    int incrementStock(@Param("id") Long id);
    
    @Select("SELECT COUNT(*) FROM reward_redemption " +
            "WHERE resident_id = #{residentId} AND reward_item_id = #{rewardItemId} " +
            "AND status != 'CANCELLED' AND deleted = 0")
    int countRedemptionsByResidentAndItem(@Param("residentId") Long residentId, @Param("rewardItemId") Long rewardItemId);
}
