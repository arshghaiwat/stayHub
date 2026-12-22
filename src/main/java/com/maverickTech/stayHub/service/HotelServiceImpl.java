package com.maverickTech.stayHub.service;

import com.maverickTech.stayHub.dto.HotelDto;
import com.maverickTech.stayHub.dto.HotelInfoDto;
import com.maverickTech.stayHub.dto.RoomTypeDto;
import com.maverickTech.stayHub.entity.Hotel;
import com.maverickTech.stayHub.entity.RoomType;
import com.maverickTech.stayHub.entity.User;
import com.maverickTech.stayHub.exception.ResourceNotFoundException;
import com.maverickTech.stayHub.exception.UnauthorizedException;
import com.maverickTech.stayHub.repository.HotelRepository;
import com.maverickTech.stayHub.repository.InventoryRepository;
import com.maverickTech.stayHub.repository.RoomTypeRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService {
    private final InventoryRepository inventoryRepository;

    private final HotelRepository hotelRepository;
    private final ModelMapper modelMapper;
    private final InventoryService inventoryService;
    private final RoomTypeRepository roomTypeRepository;

    @Override
    public HotelDto createNewHotel(@Valid @RequestBody HotelDto hotelDto) {
        log.info("Creating new hotel with name: {}", hotelDto.getHotelName());

        Hotel hotel = modelMapper.map(hotelDto, Hotel.class);
        hotel.setHotelActiveStatus(false);

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        hotel.setOwner(user);

        HotelDto savedHotelDto = modelMapper.map(hotelRepository.save(hotel), HotelDto.class);

        log.info("Created a new hotel with ID: {}", savedHotelDto.getHotelId());

        return savedHotelDto;
    }

    @Override
    public HotelDto getHotelById(Long hotelId) {
        log.info("Fetching hotel with ID: {}", hotelId);

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException(("Hotel not found with ID: " + hotelId)));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !(authentication.getPrincipal() instanceof User)) {
            throw new AuthenticationCredentialsNotFoundException(
                    "Authentication required"
            );
        }

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(hotel.getOwner())){
            throw new UnauthorizedException("This user does not own this hotel with id: "+ hotelId);
        }

        return modelMapper.map(hotel, HotelDto.class);
    }


    @Override
    public List<HotelDto> getAllHotels(){
        log.info("Fetching all the hotels");

        List<Hotel> hotels = hotelRepository.findAll();

        return hotels.stream().map( hotel -> modelMapper.map(hotel, HotelDto.class)).toList();
    }


    @Override
    public HotelDto updateHotelById(Long hotelId, HotelDto hotelDto) {
         log.info("Updating hotel with ID: {}", hotelId);

         Hotel hotel = hotelRepository.findById(hotelId)
                 .orElseThrow(
                         ()->new ResourceNotFoundException("Hotel not found with ID: " + hotelId)
                 );

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(hotel.getOwner())){
            throw new UnauthorizedException("This user does not own this hotel with id: "+ hotelId);
        }

         modelMapper.map(hotelDto, hotel);

         hotelRepository.save(hotel);

         return modelMapper.map(hotel, HotelDto.class);

    }

    @Override
    @Transactional
    public Boolean deleteHotelById(Long hotelId) {
        log.info("Deleting hotel with ID: {}", hotelId);

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(hotel.getOwner())){
            throw new UnauthorizedException("This user does not own this hotel with id: "+ hotelId);
        }

        for(RoomType roomType: hotel.getRoomType()){
            inventoryService.deleteAllInventories(roomType);
            roomTypeRepository.deleteById(roomType.getRoomTypeId());
        }

        hotelRepository.deleteById(hotelId);

        return true;
        //To check: delete the future inventories for this hotel and also delete the future bookings for this hotel

    }

    @Override
    @Transactional
    public void changeHotelActiveStatus(Long hotelId){
        log.info("Activating hotel with ID: {}", hotelId);

       Hotel hotel = hotelRepository.findById(hotelId)
               .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(hotel.getOwner())){
            throw new UnauthorizedException("This user does not own this hotel with id: "+ hotelId);
        }

       hotel.setHotelActiveStatus(true);

       hotelRepository.save(hotel);
        log.info("Activated hotel with ID: {}", hotelId);

        //TODO: create inventory for all the rooms in this hotel
        //assuming only to do  it once.
        for(RoomType roomType: hotel.getRoomType()){
            inventoryService.initializeRoomForAYear(roomType);
        }
    }


    @Override
    public HotelInfoDto getHotelInfoById(Long hotelId) {
        log.info("Activating hotel with ID: {}", hotelId);

        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        List<RoomType> roomTypes = roomTypeRepository.findByHotelAndActiveStatusTrue(hotel);

        HotelDto hotelDto = modelMapper.map(hotel, HotelDto.class);

        List<RoomTypeDto> roomTypeDtos = hotel
                .getRoomType()
                .stream()
                .map((element) -> modelMapper.map(element, RoomTypeDto.class))
                .toList();

        return new HotelInfoDto(hotelDto, roomTypeDtos);
    }
}
