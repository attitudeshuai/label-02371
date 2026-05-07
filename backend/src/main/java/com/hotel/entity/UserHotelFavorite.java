package com.hotel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_hotel_favorite")
public class UserHotelFavorite {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long hotelId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
