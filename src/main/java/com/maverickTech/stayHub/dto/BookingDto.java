package com.maverickTech.stayHub.dto;

import com.maverickTech.stayHub.entity.*;
import com.maverickTech.stayHub.entity.enums.BookingStatus;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Data
public class BookingDto {
    private long bookingId;
    private RoomTypeDto roomType;
    private List<Payment> payments;
    private Integer roomsCount;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private BookingStatus bookingStatus;
    private Set<GuestDto> guests;

}
