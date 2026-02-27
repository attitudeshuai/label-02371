package com.hotel.controller;

import com.hotel.annotation.Log;
import com.hotel.common.PageResult;
import com.hotel.common.Result;
import com.hotel.dto.HotelRequest;
import com.hotel.entity.Hotel;
import com.hotel.service.HotelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    @GetMapping("/api/hotels")
    public Result<PageResult<Hotel>> page(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        return Result.success(hotelService.page(current, size, name, status));
    }

    @GetMapping("/api/hotels/{id}")
    public Result<Hotel> getById(@PathVariable Long id) {
        return Result.success(hotelService.getById(id));
    }

    @Log(module = "酒店管理", operation = "新增酒店")
    @PostMapping("/api/admin/hotels")
    public Result<Void> create(@Valid @RequestBody HotelRequest request) {
        Hotel hotel = new Hotel();
        BeanUtils.copyProperties(request, hotel);
        hotelService.create(hotel);
        return Result.success();
    }

    @Log(module = "酒店管理", operation = "更新酒店")
    @PutMapping("/api/admin/hotels/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody HotelRequest request) {
        Hotel hotel = new Hotel();
        BeanUtils.copyProperties(request, hotel);
        hotel.setId(id);
        hotelService.update(hotel);
        return Result.success();
    }

    @Log(module = "酒店管理", operation = "删除酒店")
    @DeleteMapping("/api/admin/hotels/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        hotelService.delete(id);
        return Result.success();
    }
}
