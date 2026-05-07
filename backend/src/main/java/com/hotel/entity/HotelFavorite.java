package com.hotel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("hotel_favorite")
public class HotelFavorite {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long hotelId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String hotelName;
    @TableField(exist = false)
    private String hotelAddress;
    @TableField(exist = false)
    private String hotelPhone;
    @TableField(exist = false)
    private String hotelCoverImage;
    @TableField(exist = false)
    private BigDecimal hotelRating;
}
