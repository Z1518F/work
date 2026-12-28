package com.campus.venue.service;

import com.campus.venue.dto.CategorySaveDTO;
import com.campus.venue.vo.VenueCategoryVO;

import java.util.List;

public interface VenueCategoryService {

    List<VenueCategoryVO> list();

    void create(CategorySaveDTO dto);

    void update(Long id, CategorySaveDTO dto);

    void delete(Long id);
}
