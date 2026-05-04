package com.za.waste.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.za.waste.entity.Community;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

@Mapper
public interface CommunityMapper extends BaseMapper<Community> {
    
    @Select("SELECT * FROM community WHERE name = #{name} AND deleted = 0")
    Optional<Community> findByName(@Param("name") String name);
    
    @Select("SELECT * FROM community WHERE enabled = 1 AND deleted = 0 ORDER BY name")
    List<Community> findAllEnabled();
    
    @Select("SELECT COUNT(*) FROM resident WHERE community_id = #{communityId} AND deleted = 0")
    int countResidentsByCommunityId(@Param("communityId") Long communityId);
}
