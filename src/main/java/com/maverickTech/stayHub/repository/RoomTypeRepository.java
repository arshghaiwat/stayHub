package com.maverickTech.stayHub.repository;

import com.maverickTech.stayHub.entity.Booking;
import com.maverickTech.stayHub.entity.Hotel;
import com.maverickTech.stayHub.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface RoomTypeRepository extends JpaRepository<RoomType, Long> {
    List<RoomType> findByHotelAndActiveStatusTrue(Hotel hotel);
}
