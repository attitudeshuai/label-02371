package com.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.entity.HotelFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface HotelFavoriteMapper extends BaseMapper<HotelFavorite> {

    @Select("SELECT hf.*, h.name as hotel_name, h.address as hotel_address, " +
            "h.phone as hotel_phone, h.cover_image as hotel_cover_image, h.rating as hotel_rating " +
            "FROM hotel_favorite hf " +
            "INNER JOIN hotel h ON hf.hotel_id = h.id " +
            "WHERE hf.user_id = #{userId} " +
            "ORDER BY hf.created_at DESC")
    IPage<HotelFavorite> selectPageWithHotel(Page<HotelFavorite> page, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM hotel_favorite WHERE user_id = #{userId} AND hotel_id = #{hotelId}")
    int countByUserIdAndHotelId(@Param("userId") Long userId, @Param("hotelId") Long hotelId);
}
