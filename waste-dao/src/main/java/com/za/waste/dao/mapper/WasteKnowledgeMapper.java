package com.za.waste.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.za.waste.entity.WasteKnowledge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Optional;

@Mapper
public interface WasteKnowledgeMapper extends BaseMapper<WasteKnowledge> {
    
    @Select("SELECT * FROM waste_knowledge " +
            "WHERE category_id = #{categoryId} AND enabled = 1 AND deleted = 0 " +
            "ORDER BY view_count DESC")
    List<WasteKnowledge> findByCategoryId(@Param("categoryId") Long categoryId);
    
    @Select("SELECT * FROM waste_knowledge WHERE item_name = #{itemName} AND deleted = 0")
    Optional<WasteKnowledge> findByItemName(@Param("itemName") String itemName);
    
    @Select("SELECT * FROM waste_knowledge " +
            "WHERE (item_name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR JSON_CONTAINS(search_keywords, JSON_QUOTE(#{keyword}))) " +
            "AND enabled = 1 AND deleted = 0 " +
            "ORDER BY view_count DESC LIMIT 10")
    List<WasteKnowledge> searchByKeyword(@Param("keyword") String keyword);
    
    @Update("UPDATE waste_knowledge SET view_count = view_count + 1 WHERE id = #{id} AND deleted = 0")
    int incrementViewCount(@Param("id") Long id);
    
    @Select("SELECT * FROM waste_knowledge " +
            "WHERE category_id = #{categoryId} AND enabled = 1 AND deleted = 0 " +
            "ORDER BY view_count DESC LIMIT 5")
    List<WasteKnowledge> findTop5ByCategoryId(@Param("categoryId") Long categoryId);
}
