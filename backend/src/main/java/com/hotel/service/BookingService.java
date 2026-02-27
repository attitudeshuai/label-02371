package com.hotel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.BusinessException;
import com.hotel.common.PageResult;
import com.hotel.dto.BookingRequest;
import com.hotel.entity.Booking;
import com.hotel.entity.Room;
import com.hotel.mapper.BookingMapper;
import com.hotel.mapper.RoomMapper;
import com.hotel.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingMapper bookingMapper;
    private final RoomMapper roomMapper;
    
    /**
     * 预订状态枚举
     * 0-待确认, 1-已确认, 2-已入住, 3-已完成, 4-已取消
     */
    private static final int STATUS_PENDING = 0;
    private static final int STATUS_CONFIRMED = 1;
    private static final int STATUS_CHECKED_IN = 2;
    private static final int STATUS_COMPLETED = 3;
    private static final int STATUS_CANCELLED = 4;
    
    /**
     * 状态流转规则：当前状态 -> 允许的目标状态集合
     */
    private static final Map<Integer, Set<Integer>> STATUS_TRANSITIONS = new HashMap<>();
    static {
        // 待确认 -> 已确认、已取消
        STATUS_TRANSITIONS.put(STATUS_PENDING, new HashSet<>(Arrays.asList(STATUS_CONFIRMED, STATUS_CANCELLED)));
        // 已确认 -> 已入住、已取消
        STATUS_TRANSITIONS.put(STATUS_CONFIRMED, new HashSet<>(Arrays.asList(STATUS_CHECKED_IN, STATUS_CANCELLED)));
        // 已入住 -> 已完成
        STATUS_TRANSITIONS.put(STATUS_CHECKED_IN, new HashSet<>(Collections.singletonList(STATUS_COMPLETED)));
        // 已完成 -> 无法变更
        STATUS_TRANSITIONS.put(STATUS_COMPLETED, new HashSet<>());
        // 已取消 -> 无法变更
        STATUS_TRANSITIONS.put(STATUS_CANCELLED, new HashSet<>());
    }
    
    private static final Map<Integer, String> STATUS_NAMES = new HashMap<>();
    static {
        STATUS_NAMES.put(STATUS_PENDING, "待确认");
        STATUS_NAMES.put(STATUS_CONFIRMED, "已确认");
        STATUS_NAMES.put(STATUS_CHECKED_IN, "已入住");
        STATUS_NAMES.put(STATUS_COMPLETED, "已完成");
        STATUS_NAMES.put(STATUS_CANCELLED, "已取消");
    }

    public PageResult<Booking> page(int current, int size, Long userId, Integer status) {
        Page<Booking> page = new Page<>(current, size);
        return PageResult.of(bookingMapper.selectPageWithDetail(page, userId, status));
    }

    public PageResult<Booking> myBookings(int current, int size, Integer status) {
        return page(current, size, UserContext.getUserId(), status);
    }

    public Booking getById(Long id) {
        return bookingMapper.selectWithDetail(id);
    }

    public void create(BookingRequest request) {
        Room room = roomMapper.selectById(request.getRoomId());
        if (room == null || room.getStatus() != 1) {
            throw new BusinessException("房间不可用");
        }

        // 校验入住日期不能早于今天
        if (request.getCheckInDate().isBefore(LocalDate.now())) {
            throw new BusinessException("入住日期不能早于今天");
        }

        if (request.getCheckInDate().isAfter(request.getCheckOutDate()) ||
            request.getCheckInDate().isEqual(request.getCheckOutDate())) {
            throw new BusinessException("入住日期必须早于离店日期");
        }
        
        // 检查房间在该日期范围内是否有冲突预订
        int conflictCount = bookingMapper.countConflictBookings(
            request.getRoomId(), 
            request.getCheckInDate(), 
            request.getCheckOutDate()
        );
        if (conflictCount > 0) {
            throw new BusinessException("该房间在所选日期范围内已被预订，请选择其他日期或房间");
        }

        long days = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
        BigDecimal totalPrice = room.getPrice().multiply(BigDecimal.valueOf(days));

        Booking booking = new Booking();
        booking.setUserId(UserContext.getUserId());
        booking.setRoomId(request.getRoomId());
        booking.setCheckInDate(request.getCheckInDate());
        booking.setCheckOutDate(request.getCheckOutDate());
        booking.setTotalPrice(totalPrice);
        booking.setStatus(STATUS_PENDING);
        booking.setRemark(request.getRemark());
        bookingMapper.insert(booking);
        log.info("创建预订: userId={}, roomId={}, checkIn={}, checkOut={}", 
            booking.getUserId(), booking.getRoomId(), 
            request.getCheckInDate(), request.getCheckOutDate());
    }

    public void cancel(Long id) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw new BusinessException("预订不存在");
        }
        if (!booking.getUserId().equals(UserContext.getUserId()) && !UserContext.isAdmin()) {
            throw new BusinessException("无权操作");
        }
        
        // 使用状态机校验
        validateStatusTransition(booking.getStatus(), STATUS_CANCELLED);
        
        booking.setStatus(STATUS_CANCELLED);
        bookingMapper.updateById(booking);
        log.info("取消预订: id={}", id);
    }

    public void updateStatus(Long id, Integer newStatus) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw new BusinessException("预订不存在");
        }
        
        // 校验状态流转是否合法
        validateStatusTransition(booking.getStatus(), newStatus);
        
        booking.setStatus(newStatus);
        bookingMapper.updateById(booking);
        log.info("更新预订状态: id={}, {} -> {}", id, 
            STATUS_NAMES.get(booking.getStatus()), STATUS_NAMES.get(newStatus));
    }
    
    /**
     * 校验状态流转是否合法
     */
    private void validateStatusTransition(Integer currentStatus, Integer newStatus) {
        if (currentStatus.equals(newStatus)) {
            return; // 状态未变更，允许
        }
        
        Set<Integer> allowedStatuses = STATUS_TRANSITIONS.get(currentStatus);
        if (allowedStatuses == null || !allowedStatuses.contains(newStatus)) {
            String currentName = STATUS_NAMES.getOrDefault(currentStatus, "未知");
            String newName = STATUS_NAMES.getOrDefault(newStatus, "未知");
            throw new BusinessException(
                String.format("状态流转不合法：不能从「%s」变更为「%s」", currentName, newName)
            );
        }
    }
}
