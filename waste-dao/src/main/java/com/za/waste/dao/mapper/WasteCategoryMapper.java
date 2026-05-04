package com.za.waste.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.za.waste.entity.WasteCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

@Mapper
public interface WasteCategoryMapper extends BaseMapper<WasteCategory> {
    
    @Select("SELECT * FROM waste_category WHERE parent_id IS NULL AND enabled = 1 AND deleted = 0 ORDER BY sort_order")
    List<WasteCategory> findRootCategories();
    
    @Select("SELECT * FROM waste_category WHERE parent_id = #{parentId} AND enabled = 1 AND deleted = 0 ORDER BY sort_order")
    List<WasteCategory> findByParentId(@Param("parentId") Long parentId);
    
    @Select("SELECT * FROM waste_category WHERE name = #{name} AND deleted = 0")
    Optional<WasteCategory> findByName(@Param("name") String name);
    
    @Select("SELECT c.* FROM waste_category c " +
            "JOIN waste_knowledge k ON c.id = k.category_id " +
            "WHERE k.item_name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR JSON_CONTAINS(k.search_keywords, JSON_QUOTE(#{keyword})) " +
            "AND c.enabled = 1 AND c.deleted = 0 " +
            "GROUP BY c.id LIMIT 1")
    Optional<WasteCategory> findByKeyword(@Param("keyword") String keyword);
}
