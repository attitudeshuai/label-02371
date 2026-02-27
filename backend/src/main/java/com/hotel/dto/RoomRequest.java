package com.hotel.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class RoomRequest {
    
    @NotNull(message = "酒店ID不能为空")
    private Long hotelId;
    
    @NotBlank(message = "房间名称不能为空")
    @Size(max = 100, message = "房间名称不能超过100个字符")
    private String name;
    
    @NotBlank(message = "房型不能为空")
    @Size(max = 50, message = "房型不能超过50个字符")
    private String roomType;
    
    @NotNull(message = "价格不能为空")
    @Positive(message = "价格必须大于0")
    @Digits(integer = 8, fraction = 2, message = "价格格式不正确")
    private BigDecimal price;
    
    @NotNull(message = "容纳人数不能为空")
    @Min(value = 1, message = "容纳人数至少为1人")
    @Max(value = 10, message = "容纳人数不能超过10人")
    private Integer capacity;
    
    private Integer status = 1;
}
