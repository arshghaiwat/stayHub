package com.maverickTech.stayHub.service;

import com.maverickTech.stayHub.dto.BookingDto;
import com.maverickTech.stayHub.dto.BookingRequest;
import com.maverickTech.stayHub.dto.GuestDto;
import com.maverickTech.stayHub.entity.*;
import com.maverickTech.stayHub.entity.enums.BookingStatus;
import com.maverickTech.stayHub.exception.ResourceNotFoundException;
import com.maverickTech.stayHub.exception.UnauthorizedException;
import com.maverickTech.stayHub.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService{
    private final GuestRepository guestRepository;

    private final BookingRepository bookingRepository;
    private final HotelRepository hotelRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final InventoryRepository inventoryRepository;
    private final ModelMapper modelMapper;

    public boolean hasBookingExpired(Booking booking){
        return booking.getCreatedDate().plusMinutes(10).isBefore(LocalDateTime.now());
    }

    public User getCurrentUser(){
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @Override
    public BookingDto addGuests(Long bookingId, List<GuestDto> guestDtoList) {
        log.info("Adding guests for bookingId: {}", bookingId );

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(()-> new ResourceNotFoundException("Booking not found with id: "+bookingId));

        User user = getCurrentUser();
        if(!user.equals(booking.getUser())){
            throw new UnauthorizedException("Booking does not belong to this user with id: "+user.getUserId());
        }

        if(hasBookingExpired(booking)){
            throw new IllegalStateException("Booking has already expired");
        }



        if(booking.getBookingStatus() != BookingStatus.RESERVED){
            throw new IllegalArgumentException("Booking is not under reserved state, cannot add guests.");
        }

        for(GuestDto guestDto: guestDtoList){
            Guest guest = modelMapper.map(guestDto, Guest.class);
            guest.setUser(getCurrentUser());
            guest = guestRepository.save(guest);
            booking.getGuests().add(guest);
        }

        booking.setBookingStatus(BookingStatus.GUESTS_ADDED);
        booking = bookingRepository.save(booking);

        return modelMapper.map(booking, BookingDto.class);

    }

    @Override
    @Transactional
    public BookingDto initialiseBooking(BookingRequest bookingRequest) {

        log.info("Initializing booking for hotel: {}, roomType: {}, dates {} - {}", bookingRequest.getHotelId(), bookingRequest.getRoomTypeId(), bookingRequest.getCheckInDate(), bookingRequest.getCheckOutDate());

        if (bookingRequest.getCheckInDate() == null ||
                bookingRequest.getCheckOutDate() == null ||
                !bookingRequest.getCheckOutDate()
                        .isAfter(bookingRequest.getCheckInDate())) {

            throw new IllegalArgumentException("Invalid booking dates");
        }

        if (bookingRequest.getRoomsCount() == null ||
                bookingRequest.getRoomsCount() <= 0) {
            throw new IllegalArgumentException("Rooms count must be positive");
        }

        //get hotel
        Hotel hotel = hotelRepository
                .findById(bookingRequest.getHotelId())
                .orElseThrow(()-> new ResourceNotFoundException("Hotel not found with id: "+ bookingRequest.getHotelId()));

        //check roomType
        RoomType roomType = roomTypeRepository
                .findByRoomTypeIdAndHotelId(bookingRequest.getHotelId(), bookingRequest.getRoomTypeId())
                .orElseThrow(()-> new ResourceNotFoundException("Room not found with id: "+ bookingRequest.getRoomTypeId()));

        if (!Boolean.TRUE.equals(hotel.getHotelActiveStatus())) {
            throw new IllegalStateException("Hotel is currently inactive");
        }

        if (!Boolean.TRUE.equals(roomType.getActiveStatus())) {
            throw new IllegalStateException("Room type is currently inactive");
        }

        if (!roomType.getHotel().getHotelId()
                .equals(hotel.getHotelId())) {
            throw new IllegalArgumentException(
                    "Room type does not belong to this hotel"
            );
        }

        //find inventory for this and lock inventory
        List<Inventory> inventoryList =  inventoryRepository.findAndLockAvailableInventory(
                bookingRequest.getRoomTypeId(),
                bookingRequest.getCheckInDate(),
                bookingRequest.getCheckOutDate(),
                bookingRequest.getRoomsCount()
        );



        long daysCount = ChronoUnit.DAYS.between(bookingRequest.getCheckInDate(), bookingRequest.getCheckOutDate());

        if(inventoryList.size() != daysCount){
            throw new IllegalStateException("Room is not available anymore");
        }

        //Reserve Rooms or update bookedCount

        for( Inventory inventory: inventoryList){
            int available = inventory.getTotalCount() - inventory.getReservedCount() - inventory.getBookedCount();

            if(available < bookingRequest.getRoomsCount()){
                throw new IllegalStateException(
                        "Rooms are no longer available"
                );
            }

            inventory.setReservedCount(inventory.getReservedCount() + bookingRequest.getRoomsCount());
        }

        inventoryRepository.saveAll(inventoryList);

        User user = new User();
        user.setUserId(1L);

        //TODO -  Calculate Dynamic pricing
        Booking booking = Booking.builder()
                .bookingStatus(BookingStatus.RESERVED)
                .hotel(hotel)
                .roomType(roomType)
                .checkInDate(bookingRequest.getCheckInDate())
                .checkOutDate(bookingRequest.getCheckOutDate())
                .user(user)
                .roomsCount(bookingRequest.getRoomsCount())
                .amount(BigDecimal.TEN)
                .build();

        booking = bookingRepository.save(booking);
        return modelMapper.map(booking, BookingDto.class);
    }
}
