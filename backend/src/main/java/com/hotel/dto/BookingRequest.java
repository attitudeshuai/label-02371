package com.hotel.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class BookingRequest {
    @NotNull(message = "房间ID不能为空")
    private Long roomId;
    
    @NotNull(message = "入住日期不能为空")
    @FutureOrPresent(message = "入住日期不能早于今天")
    private LocalDate checkInDate;
    
    @NotNull(message = "离店日期不能为空")
    private LocalDate checkOutDate;
    
    private String remark;
}
