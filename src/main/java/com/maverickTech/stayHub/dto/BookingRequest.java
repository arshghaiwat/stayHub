package com.maverickTech.stayHub.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class BookingRequest {
    private Long HotelId;
    private Long roomTypeId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer roomsCount;
}
