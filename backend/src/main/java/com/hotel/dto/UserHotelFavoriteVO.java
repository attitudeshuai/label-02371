package com.hotel.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UserHotelFavoriteVO {
    private Long id;
    private Long hotelId;
    private LocalDateTime createdAt;
    private String hotelName;
    private String address;
    private String phone;
    private String description;
    private String coverImage;
    private BigDecimal rating;
    private Integer status;
}
