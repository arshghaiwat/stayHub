package com.maverickTech.stayHub.service;

import com.maverickTech.stayHub.dto.HotelDto;
import com.maverickTech.stayHub.dto.HotelPriceDto;
import com.maverickTech.stayHub.dto.HotelSearchRequest;
import com.maverickTech.stayHub.dto.RoomTypeDto;
import com.maverickTech.stayHub.entity.RoomType;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface InventoryService {

    void initializeRoomForAYear(RoomType roomType);

    void deleteAllInventories(RoomType roomType);

    Page<HotelDto> searchHotels(HotelSearchRequest hotelSearchRequest);

    List<RoomTypeDto> getAvailableRoomTypes(
            Long hotelId,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            Integer roomsCount
    );

    Page<HotelPriceDto> searchHotelWithPrice(HotelSearchRequest hotelSearchRequest);
}
