package com.maverickTech.stayHub.service;

import com.maverickTech.stayHub.dto.HotelDto;
import com.maverickTech.stayHub.dto.HotelInfoDto;
import com.maverickTech.stayHub.entity.Hotel;

import java.util.List;

public interface HotelService {

    HotelDto createNewHotel(HotelDto hotelDto);

    HotelDto getHotelById(Long hotelId);

    HotelDto updateHotelById(Long hotelId, HotelDto hotelDto);

    Boolean deleteHotelById(Long hotelId);

    List<HotelDto> getAllHotels();

    void changeHotelActiveStatus(Long hotelId);

    HotelInfoDto getHotelInfoById(Long hotelId);
}
