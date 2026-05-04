package com.za.waste.service;

import com.za.waste.dao.mapper.WasteCategoryMapper;
import com.za.waste.dao.mapper.WasteKnowledgeMapper;
import com.za.waste.entity.WasteCategory;
import com.za.waste.entity.WasteKnowledge;
import com.za.waste.entity.dto.WasteSearchResultVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WasteService {
    
    private final WasteCategoryMapper categoryMapper;
    private final WasteKnowledgeMapper knowledgeMapper;
    
    @Cacheable(value = "wasteCategories")
    public List<WasteCategory> getRootCategories() {
        return categoryMapper.findRootCategories();
    }
    
    public List<WasteCategory> getCategoriesByParent(Long parentId) {
        return categoryMapper.findByParentId(parentId);
    }
    
    @Cacheable(value = "wasteKnowledge", key = "#categoryId")
    public List<WasteKnowledge> getKnowledgeByCategory(Long categoryId) {
        return knowledgeMapper.findByCategoryId(categoryId);
    }
    
    public List<WasteSearchResultVO> search(String keyword) {
        log.debug("Searching waste knowledge with keyword: {}", keyword);
        
        List<WasteKnowledge> results = knowledgeMapper.searchByKeyword(keyword);
        
        return results.stream()
                .map(this::toSearchResult)
                .collect(Collectors.toList());
    }
    
    public WasteSearchResultVO getKnowledgeById(Long id) {
        WasteKnowledge knowledge = knowledgeMapper.selectById(id);
        if (knowledge == null) {
            return null;
        }
        
        knowledgeMapper.incrementViewCount(id);
        
        return toSearchResult(knowledge);
    }
    
    private WasteSearchResultVO toSearchResult(WasteKnowledge knowledge) {
        WasteCategory category = null;
        if (knowledge.getCategoryId() != null) {
            category = categoryMapper.selectById(knowledge.getCategoryId());
        }
        
        return WasteSearchResultVO.builder()
                .itemName(knowledge.getItemName())
                .correctCategory(knowledge.getCorrectCategory())
                .categoryId(knowledge.getCategoryId())
                .categoryColor(category != null ? category.getColor() : null)
                .categoryIcon(category != null ? category.getIcon() : null)
                .disposalTip(knowledge.getDisposalTip())
                .commonMistakes(knowledge.getCommonMistakes())
                .imageUrl(knowledge.getImageUrl())
                .pointsMultiplier(category != null ? category.getPointsMultiplier() : null)
                .build();
    }
    
    public Optional<WasteCategory> getCategoryById(Long id) {
        return Optional.ofNullable(categoryMapper.selectById(id));
    }
}
