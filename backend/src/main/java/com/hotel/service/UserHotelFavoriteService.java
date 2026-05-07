package com.hotel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.BusinessException;
import com.hotel.common.PageResult;
import com.hotel.dto.UserHotelFavoriteVO;
import com.hotel.entity.Hotel;
import com.hotel.entity.UserHotelFavorite;
import com.hotel.mapper.HotelMapper;
import com.hotel.mapper.UserHotelFavoriteMapper;
import com.hotel.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserHotelFavoriteService {

    private final UserHotelFavoriteMapper favoriteMapper;
    private final HotelMapper hotelMapper;

    public void addFavorite(Long hotelId) {
        Long userId = UserContext.getUserId();
        Hotel hotel = hotelMapper.selectById(hotelId);
        if (hotel == null) {
            throw new BusinessException("酒店不存在");
        }
        if (hotel.getStatus() != 1) {
            throw new BusinessException("该酒店已下架，无法收藏");
        }
        LambdaQueryWrapper<UserHotelFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserHotelFavorite::getUserId, userId)
               .eq(UserHotelFavorite::getHotelId, hotelId);
        if (favoriteMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("已收藏该酒店，请勿重复收藏");
        }
        UserHotelFavorite favorite = new UserHotelFavorite();
        favorite.setUserId(userId);
        favorite.setHotelId(hotelId);
        favoriteMapper.insert(favorite);
        log.info("用户{}收藏酒店{}", userId, hotelId);
    }

    public void removeFavorite(Long hotelId) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<UserHotelFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserHotelFavorite::getUserId, userId)
               .eq(UserHotelFavorite::getHotelId, hotelId);
        int deleted = favoriteMapper.delete(wrapper);
        if (deleted == 0) {
            throw new BusinessException("未收藏该酒店");
        }
        log.info("用户{}取消收藏酒店{}", userId, hotelId);
    }

    public PageResult<UserHotelFavoriteVO> myFavorites(int current, int size) {
        Long userId = UserContext.getUserId();
        Page<UserHotelFavoriteVO> page = new Page<>(current, size);
        return PageResult.of(favoriteMapper.selectFavoritePage(page, userId));
    }

    public boolean isFavorite(Long hotelId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return false;
        }
        LambdaQueryWrapper<UserHotelFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserHotelFavorite::getUserId, userId)
               .eq(UserHotelFavorite::getHotelId, hotelId);
        return favoriteMapper.selectCount(wrapper) > 0;
    }
}
