package com.campus.venue.controller;

import com.campus.venue.common.R;
import com.campus.venue.dto.CategorySaveDTO;
import com.campus.venue.service.VenueCategoryService;
import com.campus.venue.vo.VenueCategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/venue-categories")
@RequiredArgsConstructor
@Tag(name = "场地分类管理")
public class VenueCategoryController {

    private final VenueCategoryService categoryService;

    @GetMapping
    @Operation(summary = "查询全部场地分类（公开）")
    public R<List<VenueCategoryVO>> list() {
        return R.ok(categoryService.list());
    }

    @PostMapping
    @Operation(summary = "新增场地分类")
    @PreAuthorize("hasAuthority('venue_category:manage')")
    public R<Void> create(@Valid @RequestBody CategorySaveDTO dto) {
        categoryService.create(dto);
        return R.ok();
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改场地分类")
    @PreAuthorize("hasAuthority('venue_category:manage')")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody CategorySaveDTO dto) {
        categoryService.update(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除场地分类，存在场地引用时拒绝")
    @PreAuthorize("hasAuthority('venue_category:manage')")
    public R<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return R.ok();
    }
}
