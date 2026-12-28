package com.campus.venue.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.venue.common.BusinessException;
import com.campus.venue.common.ErrorCode;
import com.campus.venue.common.PageResult;
import com.campus.venue.dto.VenueQuery;
import com.campus.venue.dto.VenueSaveDTO;
import com.campus.venue.entity.Reservation;
import com.campus.venue.entity.Venue;
import com.campus.venue.mapper.ReservationMapper;
import com.campus.venue.mapper.VenueCategoryMapper;
import com.campus.venue.mapper.VenueMapper;
import com.campus.venue.service.VenueService;
import com.campus.venue.vo.VenueVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 场地管理：分页筛选、详情、新增、修改、删除
 */
@Service
@RequiredArgsConstructor
public class VenueServiceImpl implements VenueService {

    private final VenueMapper venueMapper;
    private final VenueCategoryMapper categoryMapper;
    private final ReservationMapper reservationMapper;

    @Override
    public PageResult<VenueVO> page(VenueQuery query) {
        LambdaQueryWrapper<Venue> wrapper = Wrappers.lambdaQuery(Venue.class)
                .eq(query.getCategoryId() != null, Venue::getCategoryId, query.getCategoryId())
                .eq(query.getStatus() != null, Venue::getStatus, query.getStatus())
                .ge(query.getMinCapacity() != null, Venue::getCapacity, query.getMinCapacity())
                .and(StringUtils.hasText(query.getKeyword()), w -> w
                        .like(Venue::getName, query.getKeyword())
                        .or().like(Venue::getCode, query.getKeyword())
                        .or().like(Venue::getLocation, query.getKeyword()))
                .orderByDesc(Venue::getId);
        Page<VenueVO> page = new Page<>(query.getPage(), query.getSize());
        return PageResult.of(venueMapper.selectPageVO(page, wrapper));
    }

    @Override
    public VenueVO detail(Long id) {
        VenueVO vo = venueMapper.selectVOById(id);
        if (vo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "场地不存在");
        }
        return vo;
    }

    @Override
    public void create(VenueSaveDTO dto) {
        checkCategory(dto.getCategoryId());
        if (codeExists(dto.getCode().trim(), null)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "场地编号已存在");
        }
        Venue venue = new Venue();
        venue.setCategoryId(dto.getCategoryId());
        venue.setName(dto.getName().trim());
        venue.setCode(dto.getCode().trim());
        venue.setCapacity(dto.getCapacity());
        venue.setLocation(dto.getLocation().trim());
        venue.setDescription(dto.getDescription());
        venue.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        venueMapper.insert(venue);
    }

    @Override
    public void update(Long id, VenueSaveDTO dto) {
        Venue venue = venueMapper.selectById(id);
        if (venue == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "场地不存在");
        }
        checkCategory(dto.getCategoryId());
        if (codeExists(dto.getCode().trim(), id)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "场地编号已存在");
        }
        venue.setCategoryId(dto.getCategoryId());
        venue.setName(dto.getName().trim());
        venue.setCode(dto.getCode().trim());
        venue.setCapacity(dto.getCapacity());
        venue.setLocation(dto.getLocation().trim());
        venue.setDescription(dto.getDescription());
        venue.setStatus(dto.getStatus() == null ? venue.getStatus() : dto.getStatus());
        venueMapper.updateById(venue);
    }

    @Override
    public void delete(Long id) {
        Venue venue = venueMapper.selectById(id);
        if (venue == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "场地不存在");
        }
        Long reservationCount = reservationMapper.selectCount(
                Wrappers.lambdaQuery(Reservation.class).eq(Reservation::getVenueId, id));
        if (reservationCount != null && reservationCount > 0) {
            throw new BusinessException(ErrorCode.VENUE_IN_USE);
        }
        venueMapper.deleteById(id);
    }

    private void checkCategory(Long categoryId) {
        if (categoryMapper.selectById(categoryId) == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "所属分类不存在");
        }
    }

    private boolean codeExists(String code, Long excludeId) {
        Long count = venueMapper.selectCount(Wrappers.lambdaQuery(Venue.class)
                .eq(Venue::getCode, code)
                .ne(excludeId != null, Venue::getId, excludeId));
        return count != null && count > 0;
    }
}
