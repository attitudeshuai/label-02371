package com.hotel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class HotelRequest {
    
    @NotBlank(message = "酒店名称不能为空")
    @Size(max = 100, message = "酒店名称不能超过100个字符")
    private String name;
    
    @NotBlank(message = "酒店地址不能为空")
    @Size(max = 255, message = "酒店地址不能超过255个字符")
    private String address;
    
    @Size(max = 20, message = "联系电话不能超过20个字符")
    private String phone;
    
    private String coverImage;
    
    @Size(max = 1000, message = "酒店描述不能超过1000个字符")
    private String description;
    
    private Integer status = 1;
}
