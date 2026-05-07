package com.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.dto.UserHotelFavoriteVO;
import com.hotel.entity.UserHotelFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserHotelFavoriteMapper extends BaseMapper<UserHotelFavorite> {

    @Select("""
        SELECT f.id, f.hotel_id, f.created_at,
               h.name AS hotel_name, h.address, h.phone, h.description,
               h.cover_image, h.rating, h.status
        FROM user_hotel_favorite f
        LEFT JOIN hotel h ON f.hotel_id = h.id
        WHERE f.user_id = #{userId}
        ORDER BY f.created_at DESC
    """)
    IPage<UserHotelFavoriteVO> selectFavoritePage(Page<?> page, @Param("userId") Long userId);
}
