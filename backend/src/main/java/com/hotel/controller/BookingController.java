package com.hotel.controller;

import com.hotel.annotation.Log;
import com.hotel.common.PageResult;
import com.hotel.common.Result;
import com.hotel.dto.BookingRequest;
import com.hotel.entity.Booking;
import com.hotel.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping("/api/bookings")
    public Result<PageResult<Booking>> myBookings(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        return Result.success(bookingService.myBookings(current, size, status));
    }

    @GetMapping("/api/bookings/{id}")
    public Result<Booking> getById(@PathVariable Long id) {
        return Result.success(bookingService.getById(id));
    }

    @Log(module = "预订管理", operation = "创建预订")
    @PostMapping("/api/bookings")
    public Result<Void> create(@Valid @RequestBody BookingRequest request) {
        bookingService.create(request);
        return Result.success();
    }

    @Log(module = "预订管理", operation = "取消预订")
    @PutMapping("/api/bookings/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        bookingService.cancel(id);
        return Result.success();
    }

    @GetMapping("/api/admin/bookings")
    public Result<PageResult<Booking>> page(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        return Result.success(bookingService.page(current, size, userId, status));
    }

    @Log(module = "预订管理", operation = "更新状态")
    @PutMapping("/api/admin/bookings/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        bookingService.updateStatus(id, status);
        return Result.success();
    }
}
