package com.maverickTech.stayHub.service;

import com.maverickTech.stayHub.entity.RoomType;

import java.time.LocalDate;

public interface InventoryService {

    void initializeRoomForAYear(RoomType roomType);

    void deleteFutureInventories(RoomType roomType);

}
