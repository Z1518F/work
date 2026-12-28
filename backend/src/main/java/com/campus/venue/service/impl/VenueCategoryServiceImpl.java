package com.campus.venue.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campus.venue.common.BusinessException;
import com.campus.venue.common.ErrorCode;
import com.campus.venue.dto.CategorySaveDTO;
import com.campus.venue.entity.Venue;
import com.campus.venue.entity.VenueCategory;
import com.campus.venue.mapper.VenueCategoryMapper;
import com.campus.venue.mapper.VenueMapper;
import com.campus.venue.service.VenueCategoryService;
import com.campus.venue.vo.VenueCategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 场地分类管理
 */
@Service
@RequiredArgsConstructor
public class VenueCategoryServiceImpl implements VenueCategoryService {

    private final VenueCategoryMapper categoryMapper;
    private final VenueMapper venueMapper;

    @Override
    public List<VenueCategoryVO> list() {
        return categoryMapper.selectList(Wrappers.lambdaQuery(VenueCategory.class)
                        .orderByAsc(VenueCategory::getSort).orderByAsc(VenueCategory::getId))
                .stream().map(VenueCategoryVO::from).collect(Collectors.toList());
    }

    @Override
    public void create(CategorySaveDTO dto) {
        String name = dto.getName().trim();
        String code = dto.getCode().trim();
        checkUnique(name, code, null);
        VenueCategory category = new VenueCategory();
        category.setName(name);
        category.setCode(code);
        category.setSort(dto.getSort() == null ? 0 : dto.getSort());
        categoryMapper.insert(category);
    }

    @Override
    public void update(Long id, CategorySaveDTO dto) {
        VenueCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
        }
        String name = dto.getName().trim();
        String code = dto.getCode().trim();
        checkUnique(name, code, id);
        category.setName(name);
        category.setCode(code);
        category.setSort(dto.getSort() == null ? category.getSort() : dto.getSort());
        categoryMapper.updateById(category);
    }

    @Override
    public void delete(Long id) {
        VenueCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
        }
        Long venueCount = venueMapper.selectCount(Wrappers.lambdaQuery(Venue.class).eq(Venue::getCategoryId, id));
        if (venueCount != null && venueCount > 0) {
            throw new BusinessException(ErrorCode.CATEGORY_IN_USE);
        }
        categoryMapper.deleteById(id);
    }

    private void checkUnique(String name, String code, Long excludeId) {
        Long nameCount = categoryMapper.selectCount(Wrappers.lambdaQuery(VenueCategory.class)
                .eq(VenueCategory::getName, name)
                .ne(excludeId != null, VenueCategory::getId, excludeId));
        if (nameCount != null && nameCount > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "分类名称已存在");
        }
        Long codeCount = categoryMapper.selectCount(Wrappers.lambdaQuery(VenueCategory.class)
                .eq(VenueCategory::getCode, code)
                .ne(excludeId != null, VenueCategory::getId, excludeId));
        if (codeCount != null && codeCount > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "分类编码已存在");
        }
    }
}
