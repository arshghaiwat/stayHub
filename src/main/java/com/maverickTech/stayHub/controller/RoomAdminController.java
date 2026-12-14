package com.maverickTech.stayHub.controller;

import com.maverickTech.stayHub.dto.RoomTypeDto;
import com.maverickTech.stayHub.service.RoomTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/hotels/{hotelId}/rooms")
@RequiredArgsConstructor
public class RoomAdminController {

    private final RoomTypeService roomTypeService;

    @PostMapping
    public ResponseEntity<RoomTypeDto> createNewRoom(@PathVariable Long hotelId, @RequestBody RoomTypeDto roomTypeDto){

        RoomTypeDto room = roomTypeService.createNewRoom(roomTypeDto, hotelId );

        return new ResponseEntity<>(room, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<RoomTypeDto>> getAllRoomsInHotel(@PathVariable Long hotelId){
        return new ResponseEntity<>(roomTypeService.getAllRoomsInHotel(hotelId), HttpStatus.OK);
    }

    @GetMapping("/{roomTypeId}")
    public ResponseEntity<RoomTypeDto> getRoomById(@PathVariable Long roomTypeId){
        return ResponseEntity.ok(roomTypeService.getRoomByID(roomTypeId));
    }

    @DeleteMapping("/{roomTypeId}")
    public ResponseEntity<RoomTypeDto> deleteRoomById(@PathVariable Long roomTypeId){
        roomTypeService.deleteRoomById(roomTypeId);
        return ResponseEntity.noContent().build();
    }


}
