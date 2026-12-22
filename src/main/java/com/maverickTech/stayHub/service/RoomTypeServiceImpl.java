package com.maverickTech.stayHub.service;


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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomTypeServiceImpl implements RoomTypeService{

    private final RoomTypeRepository roomTypeRepository;
    private final HotelRepository hotelRepository;
    private final InventoryService inventoryService;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public RoomTypeDto createNewRoom(RoomTypeDto roomTypeDto, Long hotelId) {
        log.info("Creating a new room in hotel with ID: {}", hotelId);

        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(user.equals(hotel.getOwner())){
            throw new UnauthorizedException("This user does not own this hotel with id: "+ hotelId);
        }

        RoomType roomType  = modelMapper.map(roomTypeDto, RoomType.class);

        roomType.setHotel(hotel);
        hotel.getRoomType().add(roomType);

        roomType = roomTypeRepository.save(roomType);

        //TODO: once room created, create inventory as well.
        if(hotel.getHotelActiveStatus()){
            inventoryService.initializeRoomForAYear(roomType);
        }

        return modelMapper.map(roomType, RoomTypeDto.class);
    }

    @Override
    public List<RoomTypeDto> getAllRoomsInHotel(Long hotelId) {
        log.info("Getting all rooms in hotel with ID: {}", hotelId);

        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(user.equals(hotel.getOwner())){
            throw new UnauthorizedException("This user does not own this hotel with id: "+ hotelId);
        }

        return hotel.getRoomType()
                .stream()
                .map((h)-> modelMapper.map(h, RoomTypeDto.class))
                .collect(Collectors.toList());

    }

    @Override
    public RoomTypeDto getRoomByID(Long hotelId, Long roomTypeId) {
        log.info("Getting the room with ID: {}", roomTypeId);

        RoomType roomType = roomTypeRepository.findByRoomTypeIdAndHotelId(hotelId,roomTypeId)
                .orElseThrow(()-> new ResourceNotFoundException("Room does not exist in this hotel with the given ID " + roomTypeId));


        return modelMapper.map(roomType, RoomTypeDto.class);
    }

    @Override
    @Transactional
    public void deleteRoomById(Long hotelId, Long roomTypeId) {
        log.info("Deleting the room with ID: {}", roomTypeId);


        RoomType roomType = roomTypeRepository
                .findByRoomTypeIdAndHotelId(hotelId, roomTypeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room type " + roomTypeId +
                                " does not exist in hotel " + hotelId
                ));

        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(user.equals(hotel.getOwner())){
            throw new UnauthorizedException("This user does not own this hotel with id: "+ hotelId);
        }

        inventoryService.deleteAllInventories(roomType);
        roomTypeRepository.delete(roomType);

        //TODO: delete all future repositories for this room

    }
}
