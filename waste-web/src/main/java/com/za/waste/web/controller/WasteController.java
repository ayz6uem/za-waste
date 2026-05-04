package com.za.waste.web.controller;

import com.za.waste.common.result.Result;
import com.za.waste.entity.WasteCategory;
import com.za.waste.entity.WasteKnowledge;
import com.za.waste.entity.dto.WasteSearchResultVO;
import com.za.waste.service.WasteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "垃圾分类接口")
@RestController
@RequestMapping("/api/waste")
@RequiredArgsConstructor
public class WasteController {
    
    private final WasteService wasteService;
    
    @Operation(summary = "获取分类列表")
    @GetMapping("/categories")
    public Result<List<WasteCategory>> getCategories(
            @RequestParam(required = false) Long parentId) {
        if (parentId == null) {
            return Result.success(wasteService.getRootCategories());
        }
        return Result.success(wasteService.getCategoriesByParent(parentId));
    }
    
    @Operation(summary = "搜索物品分类")
    @GetMapping("/search")
    public Result<List<WasteSearchResultVO>> search(@RequestParam String q) {
        if (q == null || q.trim().isEmpty()) {
            return Result.success(List.of());
        }
        return Result.success(wasteService.search(q.trim()));
    }
    
    @Operation(summary = "获取分类知识图鉴")
    @GetMapping("/knowledge")
    public Result<List<WasteKnowledge>> getKnowledge(
            @RequestParam(required = false) Long categoryId) {
        if (categoryId == null) {
            return Result.success(List.of());
        }
        return Result.success(wasteService.getKnowledgeByCategory(categoryId));
    }
    
    @Operation(summary = "获取知识详情")
    @GetMapping("/knowledge/{id}")
    public Result<WasteSearchResultVO> getKnowledgeDetail(@PathVariable Long id) {
        WasteSearchResultVO vo = wasteService.getKnowledgeById(id);
        if (vo == null) {
            return Result.error(404, "知识不存在");
        }
        return Result.success(vo);
    }
}
