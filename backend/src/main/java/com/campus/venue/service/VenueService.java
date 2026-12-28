package com.campus.venue.service;

import com.campus.venue.common.PageResult;
import com.campus.venue.dto.VenueQuery;
import com.campus.venue.dto.VenueSaveDTO;
import com.campus.venue.vo.VenueVO;

public interface VenueService {

    PageResult<VenueVO> page(VenueQuery query);

    VenueVO detail(Long id);

    void create(VenueSaveDTO dto);

    void update(Long id, VenueSaveDTO dto);

    void delete(Long id);
}
