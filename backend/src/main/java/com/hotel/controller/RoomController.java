package com.hotel.controller;

import com.hotel.annotation.Log;
import com.hotel.common.PageResult;
import com.hotel.common.Result;
import com.hotel.dto.RoomRequest;
import com.hotel.entity.Room;
import com.hotel.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @GetMapping("/api/rooms")
    public Result<PageResult<Room>> page(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long hotelId,
            @RequestParam(required = false) Integer status) {
        return Result.success(roomService.page(current, size, hotelId, status));
    }

    @GetMapping("/api/rooms/{id}")
    public Result<Room> getById(@PathVariable Long id) {
        return Result.success(roomService.getById(id));
    }

    @GetMapping("/api/hotels/{hotelId}/rooms")
    public Result<List<Room>> listByHotelId(@PathVariable Long hotelId) {
        return Result.success(roomService.listByHotelId(hotelId));
    }

    @Log(module = "房间管理", operation = "新增房间")
    @PostMapping("/api/admin/rooms")
    public Result<Void> create(@Valid @RequestBody RoomRequest request) {
        Room room = new Room();
        BeanUtils.copyProperties(request, room);
        roomService.create(room);
        return Result.success();
    }

    @Log(module = "房间管理", operation = "更新房间")
    @PutMapping("/api/admin/rooms/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        Room room = new Room();
        BeanUtils.copyProperties(request, room);
        room.setId(id);
        roomService.update(room);
        return Result.success();
    }

    @Log(module = "房间管理", operation = "删除房间")
    @DeleteMapping("/api/admin/rooms/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roomService.delete(id);
        return Result.success();
    }
}
