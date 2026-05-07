package com.hotel.controller;

import com.hotel.annotation.Log;
import com.hotel.common.PageResult;
import com.hotel.common.Result;
import com.hotel.entity.HotelFavorite;
import com.hotel.service.HotelFavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "酒店收藏", description = "用户收藏酒店、取消收藏、查看收藏列表")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/favorites")
public class HotelFavoriteController {

    private final HotelFavoriteService hotelFavoriteService;

    @Operation(
        summary = "查询我的收藏列表",
        description = "分页查询当前登录用户的收藏酒店列表，包含酒店基本信息"
    )
    @GetMapping
    public Result<PageResult<HotelFavorite>> myFavorites(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页数量", example = "10") @RequestParam(defaultValue = "10") int size) {
        return Result.success(hotelFavoriteService.myFavorites(current, size));
    }

    @Operation(
        summary = "收藏酒店",
        description = "当前登录用户收藏指定酒店，同一酒店不能重复收藏",
        responses = {
            @ApiResponse(responseCode = "200", description = "收藏成功"),
            @ApiResponse(responseCode = "500", description = "酒店不存在 / 酒店已下架 / 已收藏")
        }
    )
    @Log(module = "酒店收藏", operation = "收藏酒店")
    @PostMapping("/{hotelId}")
    public Result<Void> addFavorite(
            @Parameter(description = "酒店ID", required = true) @PathVariable Long hotelId) {
        hotelFavoriteService.addFavorite(hotelId);
        return Result.success();
    }

    @Operation(
        summary = "取消收藏",
        description = "当前登录用户取消收藏指定酒店",
        responses = {
            @ApiResponse(responseCode = "200", description = "取消成功"),
            @ApiResponse(responseCode = "500", description = "该酒店未收藏")
        }
    )
    @Log(module = "酒店收藏", operation = "取消收藏")
    @DeleteMapping("/{hotelId}")
    public Result<Void> removeFavorite(
            @Parameter(description = "酒店ID", required = true) @PathVariable Long hotelId) {
        hotelFavoriteService.removeFavorite(hotelId);
        return Result.success();
    }

    @Operation(
        summary = "检查是否已收藏",
        description = "检查当前登录用户是否已收藏指定酒店"
    )
    @GetMapping("/{hotelId}/check")
    public Result<Boolean> isFavorite(
            @Parameter(description = "酒店ID", required = true) @PathVariable Long hotelId) {
        return Result.success(hotelFavoriteService.isFavorite(hotelId));
    }
}
