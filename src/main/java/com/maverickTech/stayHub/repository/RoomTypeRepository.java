package com.maverickTech.stayHub.repository;

import com.maverickTech.stayHub.entity.Booking;
import com.maverickTech.stayHub.entity.Hotel;
import com.maverickTech.stayHub.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface RoomTypeRepository extends JpaRepository<RoomType, Long> {

    @Query("""
        SELECT r
                FROM RoomType r
                        WHERE r.hotel.hotelId = :hotelId
                                AND r.roomTypeId = :roomTypeId
                """)
    Optional<RoomType> findByRoomTypeIdAndHotelId(Long hotelId, Long roomTypeId);

    List<RoomType> findByHotelAndActiveStatusTrue(Hotel hotel);
}
