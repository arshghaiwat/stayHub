package com.maverickTech.stayHub.dto;

import com.maverickTech.stayHub.entity.Hotel;
import com.maverickTech.stayHub.entity.RoomType;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class InventoryDto {

    private Long inventoryId;

    private Hotel hotel;

    private RoomType roomType;

    private LocalDate date;

    private Integer bookedCount;

    private Integer totalCount;

    private BigDecimal surgeFactor;

    private BigDecimal price;
    // basePrice * surgeFactor

    private String city;

    private Boolean closed;
}
