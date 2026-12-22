package com.maverickTech.stayHub.repository;

import com.maverickTech.stayHub.dto.HotelPriceDto;
import com.maverickTech.stayHub.entity.Hotel;
import com.maverickTech.stayHub.entity.HotelMinPrice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface HotelMinPriceRepository extends JpaRepository<HotelMinPrice, Long> {

    @Query("""

            SELECT new com.maverickTech.stayHub.dto.HotelPriceDto(
                i.hotel.hotelId,
                i.hotel.hotelName,
                i.hotel.hotelCity,
                i.hotel.hotelImage,
                AVG(i.price)
            )
            FROM HotelMinPrice i
            WHERE i.hotel.hotelCity = :city
                AND i.date >= :startDate
                AND i.date < :endDate
                AND i.hotel.hotelActiveStatus = true
            GROUP BY
                i.hotel.hotelId,
                i.hotel.hotelName,
                i.hotel.hotelCity,
                i.hotel.hotelImage
        """)
    Page<HotelPriceDto> findHotelsWithPrice(
            @Param("city") String city,
            @Param("startDate") LocalDate startDate,
            @Param("endDate")LocalDate endDate,
            @Param("roomsCount") Integer roomsCount,
            @Param("dateCount") Long dateCount,
            Pageable pageable
    );

    Optional<HotelMinPrice> findByHotelAndDate(Hotel hotel, LocalDate date);
}
