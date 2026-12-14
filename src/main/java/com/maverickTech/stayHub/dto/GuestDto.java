package com.maverickTech.stayHub.dto;

import com.maverickTech.stayHub.entity.Booking;
import com.maverickTech.stayHub.entity.User;
import com.maverickTech.stayHub.entity.enums.Gender;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Set;

@Data
public class GuestDto {

    private Long guestId;
    private User user;
    private String name;
    private Gender gender;
    private Integer age;
    private Set<BookingDto> bookings;

}
