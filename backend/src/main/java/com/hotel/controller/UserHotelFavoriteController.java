package com.hotel.controller;

import com.hotel.common.PageResult;
import com.hotel.common.Result;
import com.hotel.dto.UserHotelFavoriteVO;
import com.hotel.service.UserHotelFavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "酒店收藏", description = "用户收藏酒店、取消收藏、查看收藏列表")
@RestController
@RequiredArgsConstructor
public class UserHotelFavoriteController {

    private final UserHotelFavoriteService favoriteService;

    @Operation(
        summary = "收藏酒店",
        description = "登录用户收藏指定酒店，同一酒店不可重复收藏，已下架酒店无法收藏"
    )
    @PostMapping("/api/favorites/{hotelId}")
    public Result<Void> addFavorite(
            @Parameter(description = "酒店ID", required = true) @PathVariable Long hotelId) {
        favoriteService.addFavorite(hotelId);
        return Result.success();
    }

    @Operation(
        summary = "取消收藏酒店",
        description = "登录用户取消收藏指定酒店"
    )
    @DeleteMapping("/api/favorites/{hotelId}")
    public Result<Void> removeFavorite(
            @Parameter(description = "酒店ID", required = true) @PathVariable Long hotelId) {
        favoriteService.removeFavorite(hotelId);
        return Result.success();
    }

    @Operation(
        summary = "我的收藏列表",
        description = "分页查询当前登录用户的收藏酒店列表，联表返回酒店详细信息"
    )
    @GetMapping("/api/favorites")
    public Result<PageResult<UserHotelFavoriteVO>> myFavorites(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页数量", example = "10") @RequestParam(defaultValue = "10") int size) {
        return Result.success(favoriteService.myFavorites(current, size));
    }

    @Operation(
        summary = "检查是否已收藏",
        description = "查询当前登录用户是否已收藏指定酒店"
    )
    @GetMapping("/api/favorites/check")
    public Result<Boolean> isFavorite(
            @Parameter(description = "酒店ID", required = true) @RequestParam Long hotelId) {
        return Result.success(favoriteService.isFavorite(hotelId));
    }
}
