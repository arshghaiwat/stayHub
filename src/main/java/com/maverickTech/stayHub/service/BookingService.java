package com.maverickTech.stayHub.service;


import com.maverickTech.stayHub.dto.BookingDto;
import com.maverickTech.stayHub.dto.BookingRequest;
import com.maverickTech.stayHub.dto.GuestDto;

import java.util.List;

public interface BookingService {
    BookingDto initialiseBooking(BookingRequest bookingRequest);

    BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList);
}
