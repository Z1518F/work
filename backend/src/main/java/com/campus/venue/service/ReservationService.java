package com.campus.venue.service;

import com.campus.venue.common.PageResult;
import com.campus.venue.dto.ReservationCreateDTO;
import com.campus.venue.dto.ReservationQuery;
import com.campus.venue.security.LoginUser;
import com.campus.venue.vo.ReservationVO;
import com.campus.venue.vo.StatusLogVO;

import java.util.List;

public interface ReservationService {

    ReservationVO create(ReservationCreateDTO dto, Long userId);

    ReservationVO update(Long id, ReservationCreateDTO dto, LoginUser current);

    ReservationVO cancel(Long id, String remark, LoginUser current);

    ReservationVO approve(Long id, Long operatorId);

    ReservationVO reject(Long id, String remark, Long operatorId);

    ReservationVO complete(Long id, Long operatorId);

    PageResult<ReservationVO> page(ReservationQuery query, LoginUser current);

    ReservationVO detail(Long id, LoginUser current);

    List<StatusLogVO> logs(Long id, LoginUser current);
}
