package com.maverickTech.stayHub.service;

import com.maverickTech.stayHub.dto.HotelDto;
import com.maverickTech.stayHub.dto.HotelPriceDto;
import com.maverickTech.stayHub.dto.HotelSearchRequest;
import com.maverickTech.stayHub.dto.RoomTypeDto;
import com.maverickTech.stayHub.entity.Hotel;
import com.maverickTech.stayHub.entity.Inventory;
import com.maverickTech.stayHub.entity.RoomType;
import com.maverickTech.stayHub.exception.ResourceNotFoundException;
import com.maverickTech.stayHub.repository.HotelMinPriceRepository;
import com.maverickTech.stayHub.repository.HotelRepository;
import com.maverickTech.stayHub.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService{
    private final HotelMinPriceRepository hotelMinPriceRepository;
    private final HotelRepository hotelRepository;

    private final ModelMapper modelMapper;
    private final InventoryRepository inventoryRepository;

    @Override
    public void initializeRoomForAYear(RoomType roomType) {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusYears(1);

        for(; !today.isAfter(endDate); today = today.plusDays(1)){
            Inventory inventory = Inventory.builder()
                    .hotel(roomType.getHotel())
                    .roomType(roomType)
                    .bookedCount(0)
                    .reservedCount(0)
                    .city(roomType.getHotel().getHotelCity())
                    .date(today)
                    .price(roomType.getBasePrice())
                    .surgeFactor(BigDecimal.ONE)
                    .totalCount(roomType.getCount())
                    .closed(false)
                    .build();


            inventoryRepository.save(inventory);
        }
    }

    @Override
    public void deleteAllInventories(RoomType roomType) {
        log.info("Deleting the inventories of room with ID: {}", roomType.getRoomTypeId());
        LocalDate today = LocalDate.now();
        inventoryRepository.deleteByRoomType(roomType);
    }

    @Override
    public Page<HotelPriceDto> searchHotelWithPrice(HotelSearchRequest hotelSearchRequest) {
        log.info("Searching hotel list with avg price in {}", hotelSearchRequest.getCity());

        Pageable pageable = PageRequest.of(hotelSearchRequest.getPage(), hotelSearchRequest.getSize());

        if(hotelSearchRequest.getEndDate().isAfter(hotelSearchRequest.getStartDate())){
            throw new IllegalArgumentException(
                    "Check-out date must be after check-in date"
            );
        }

        long dateCount = ChronoUnit.DAYS.between(hotelSearchRequest.getStartDate(), hotelSearchRequest.getEndDate());

        Page<HotelPriceDto> hotelPriceDtos = hotelMinPriceRepository.findHotelsWithPrice(hotelSearchRequest.getCity(),
                hotelSearchRequest.getStartDate(), hotelSearchRequest.getEndDate(),
                hotelSearchRequest.getRoomsCount(), dateCount, pageable);

        return hotelPriceDtos;
    }

    @Override
    public Page<HotelDto> searchHotels(HotelSearchRequest hotelSearchRequest) {

        log.info("Searching hotels for {} city, from {} to {}", hotelSearchRequest.getCity(), hotelSearchRequest.getStartDate(), hotelSearchRequest.getEndDate());
        Pageable pageable = PageRequest.of(hotelSearchRequest.getPage(), hotelSearchRequest.getSize());

        if (!hotelSearchRequest.getEndDate().isAfter(hotelSearchRequest.getStartDate())) {
            throw new IllegalArgumentException(
                    "Check-out date must be after check-in date"
            );
        }
        long dateCount = ChronoUnit.DAYS.between(hotelSearchRequest.getStartDate(), hotelSearchRequest.getEndDate());

        Page<Hotel> hotelPage = inventoryRepository.findHotelsWithAvailableInventory(hotelSearchRequest.getCity(),
                hotelSearchRequest.getStartDate(), hotelSearchRequest.getEndDate(),
                hotelSearchRequest.getRoomsCount(), dateCount, pageable);


        return hotelPage.map((element) -> modelMapper.map(element, HotelDto.class));

    }

    //Get available rooms in a hotel
    @Override
    public List<RoomTypeDto> getAvailableRoomTypes(Long hotelId, LocalDate checkInDate, LocalDate checkOutDate, Integer roomsCount) {

        //Validate dates
        if(checkInDate == null || checkOutDate == null || !checkOutDate.isAfter(checkInDate)){
            throw new IllegalArgumentException("Invalid Booking dates");
        }

        if(roomsCount == null || roomsCount <= 0){
            throw new IllegalArgumentException("Rooms count should be positive number");
        }

        //check hotel exists
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(()->new ResourceNotFoundException(
                        "Hotel not found with id:" + hotelId
                ));

        //calculate number of nights
        long dateCount = ChronoUnit.DAYS.between(checkInDate, checkOutDate);

        //Find Available Room Types
        List<RoomType> availableRoomType = inventoryRepository.findAvailableRoomTypes(hotelId, checkInDate, checkOutDate, roomsCount, dateCount);

        //convert entities to DTO
         return availableRoomType.stream()
                 .map(roomType -> modelMapper.map(roomType, RoomTypeDto.class)).toList();

    }
}
