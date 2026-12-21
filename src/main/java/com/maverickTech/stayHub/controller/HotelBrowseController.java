package com.maverickTech.stayHub.controller;

import com.maverickTech.stayHub.dto.*;
import com.maverickTech.stayHub.repository.HotelMinPriceRepository;
import com.maverickTech.stayHub.service.HotelService;
import com.maverickTech.stayHub.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/hotels")
@RequiredArgsConstructor
public class HotelBrowseController {
    private final HotelMinPriceRepository hotelMinPriceRepository;

    private final InventoryService inventoryService;
    private final HotelService hotelService;

    @GetMapping("/search")
    public ResponseEntity<Page<HotelDto>> searchHotels(@RequestBody HotelSearchRequest hotelSearchRequest){

        Page<HotelDto> page = inventoryService.searchHotels(hotelSearchRequest);
        return new ResponseEntity<>(page, HttpStatus.OK);

    }


    @GetMapping("/search/price")
    public ResponseEntity<Page<HotelPriceDto>> searchHotelsWithPrice(@RequestBody HotelSearchRequest hotelSearchRequest){

        Page<HotelPriceDto> page = inventoryService.searchHotelWithPrice(hotelSearchRequest);
        return new ResponseEntity<>(page, HttpStatus.OK);

    }

    @GetMapping("/{hotelId}/info")
    public ResponseEntity<HotelInfoDto> getHotelInfo(@PathVariable Long hotelId){

        return ResponseEntity.ok(hotelService.getHotelInfoById(hotelId));

    }


    @GetMapping("/{hotelId}/availability")
    public ResponseEntity<List<RoomTypeDto>> getAvailableRoomTypes(
            @PathVariable Long hotelId,
            @RequestParam LocalDate checkInDate,
            @RequestParam LocalDate checkOutDate,
            @RequestParam Integer roomsCount
            ){

        return ResponseEntity.ok(inventoryService.getAvailableRoomTypes(hotelId,checkInDate,checkOutDate,roomsCount));

    }


}
