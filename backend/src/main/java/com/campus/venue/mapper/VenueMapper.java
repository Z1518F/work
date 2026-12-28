package com.campus.venue.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.campus.venue.entity.Venue;
import com.campus.venue.vo.VenueVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 场地数据访问：关联分类名称的分页查询与详情查询定义在 resources/mapper/VenueMapper.xml
 */
@Mapper
public interface VenueMapper extends BaseMapper<Venue> {

    IPage<VenueVO> selectPageVO(IPage<VenueVO> page, @Param(Constants.WRAPPER) Wrapper<Venue> wrapper);

    VenueVO selectVOById(@Param("id") Long id);

    /** 对场地记录加排他行锁，用于串行化同一场地的预约写入 */
    @Select("SELECT id FROM venue WHERE id = #{id} FOR UPDATE")
    Long lockById(@Param("id") Long id);
}
