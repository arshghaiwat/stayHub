package com.maverickTech.stayHub.service;

import com.maverickTech.stayHub.dto.HotelDto;
import com.maverickTech.stayHub.dto.RoomTypeDto;

import java.util.List;

public interface RoomTypeService {

    RoomTypeDto createNewRoom(RoomTypeDto roomTypeDto, Long hotelId);

    List<RoomTypeDto> getAllRoomsInHotel(Long hotelId);

    RoomTypeDto getRoomByID(Long hotelId, Long roomTypeId);

    void deleteRoomById(Long hotelId,Long roomTypeId);

}
