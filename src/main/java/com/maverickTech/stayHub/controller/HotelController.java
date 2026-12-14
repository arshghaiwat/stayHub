package com.maverickTech.stayHub.controller;

import com.maverickTech.stayHub.dto.HotelDto;
import com.maverickTech.stayHub.service.HotelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/admins/hotels")
@RequiredArgsConstructor
@Slf4j
public class HotelController {

    private final HotelService hotelService;

    @PostMapping
    public ResponseEntity<HotelDto> createNewHotel(@RequestBody @Valid HotelDto hotelDto){
        log.info("Received request to create a new hotel with name: {}", hotelDto.getHotelName());

        HotelDto createdHotel = hotelService.createNewHotel(hotelDto);

        log.info("Successfully created a new hotel with ID: {}", createdHotel.getHotelId());

        return new ResponseEntity<>(createdHotel, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<HotelDto>> getAllHotels(){
        log.info("Recieved request to fetch all hotels");

        List<HotelDto> hotels = hotelService.getAllHotels();

        return new ResponseEntity<>(hotels, HttpStatus.OK);

    }

    @GetMapping("/{hotelId}")
    public ResponseEntity<HotelDto> getHotelById(@PathVariable Long hotelId){

        HotelDto hotelDto = hotelService.getHotelById(hotelId);

        return new ResponseEntity<>(hotelDto, HttpStatus.OK);

    }

    @PutMapping("/{hotelId}")
    public ResponseEntity<HotelDto> updateHotel(@PathVariable Long hotelId, @RequestBody HotelDto hotelDto) {

        HotelDto updatedHotel = hotelService.updateHotelById(hotelId, hotelDto);

        return new ResponseEntity<>(updatedHotel, HttpStatus.OK);

    }

    @DeleteMapping("/{hotelId}")
    public ResponseEntity<Void> deleteHotel(@PathVariable Long hotelId) {
        hotelService.deleteHotelById(hotelId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{hotelId}")
    public ResponseEntity<Void> changeHotelActiveStatus(@PathVariable Long hotelId){
        hotelService.changeHotelActiveStatus(hotelId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
