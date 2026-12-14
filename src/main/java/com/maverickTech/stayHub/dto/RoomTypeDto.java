package com.maverickTech.stayHub.dto;

import com.maverickTech.stayHub.entity.Hotel;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RoomTypeDto {

    private Long roomTypeId;
    private Long hotelId;
    private String roomType;
    private BigDecimal basePrice;
    private String[] amenities;
    private String[] image;
    private Integer count;
    private Integer capacity;
    private Boolean activeStatus;

}
