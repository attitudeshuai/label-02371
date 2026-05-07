package com.hotel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.BusinessException;
import com.hotel.common.PageResult;
import com.hotel.entity.Hotel;
import com.hotel.entity.HotelFavorite;
import com.hotel.mapper.HotelFavoriteMapper;
import com.hotel.mapper.HotelMapper;
import com.hotel.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelFavoriteService {

    private final HotelFavoriteMapper hotelFavoriteMapper;
    private final HotelMapper hotelMapper;

    public PageResult<HotelFavorite> myFavorites(int current, int size) {
        Long userId = UserContext.getUserId();
        Page<HotelFavorite> page = new Page<>(current, size);
        return PageResult.of(hotelFavoriteMapper.selectPageWithHotel(page, userId));
    }

    public void addFavorite(Long hotelId) {
        Long userId = UserContext.getUserId();

        Hotel hotel = hotelMapper.selectById(hotelId);
        if (hotel == null) {
            throw new BusinessException("酒店不存在");
        }
        if (hotel.getStatus() != 1) {
            throw new BusinessException("酒店已下架");
        }

        int count = hotelFavoriteMapper.countByUserIdAndHotelId(userId, hotelId);
        if (count > 0) {
            throw new BusinessException("该酒店已收藏");
        }

        HotelFavorite favorite = new HotelFavorite();
        favorite.setUserId(userId);
        favorite.setHotelId(hotelId);
        hotelFavoriteMapper.insert(favorite);
        log.info("用户收藏酒店: userId={}, hotelId={}", userId, hotelId);
    }

    public void removeFavorite(Long hotelId) {
        Long userId = UserContext.getUserId();

        LambdaQueryWrapper<HotelFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HotelFavorite::getUserId, userId)
               .eq(HotelFavorite::getHotelId, hotelId);
        HotelFavorite favorite = hotelFavoriteMapper.selectOne(wrapper);

        if (favorite == null) {
            throw new BusinessException("该酒店未收藏");
        }

        hotelFavoriteMapper.deleteById(favorite.getId());
        log.info("用户取消收藏酒店: userId={}, hotelId={}", userId, hotelId);
    }

    public boolean isFavorite(Long hotelId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return false;
        }
        return hotelFavoriteMapper.countByUserIdAndHotelId(userId, hotelId) > 0;
    }
}
