package com.maverickTech.stayHub.repository;

import com.maverickTech.stayHub.entity.Hotel;
import com.maverickTech.stayHub.entity.Inventory;
import com.maverickTech.stayHub.entity.RoomType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    void deleteByRoomType(RoomType roomType);

    @Query("""
        SELECT DISTINCT i.hotel
                FROM Inventory i
                        WHERE i.city = :city
                                AND i.date >= :startDate AND i.date < :endDate
                                        AND i.closed = false
                                                AND (i.totalCount - i.bookedCount - i.reservedCount) >= :roomsCount
        GROUP BY i.hotel, i.roomType
                 HAVING COUNT(i.date) = :dateCount        
        """)
    Page<Hotel> findHotelsWithAvailableInventory(
            @Param("city") String city,
            @Param("startDate")LocalDate startDate,
            @Param("endDate")LocalDate endDate,
            @Param("roomsCount") Integer roomsCount,
            @Param("dateCount") Long dateCount,
            Pageable pageable
    );

    @Query("""
        SELECT i
            FROM Inventory i
                WHERE i.roomType.roomTypeId = :roomTypeId
                    AND i.date >= :startDate AND i.date < :endDate
                        AND i.closed = false
                            AND (i.totalCount - i.bookedCount - i.reservedCount)>= :roomsCount
    """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> findAndLockAvailableInventory(
            @Param("roomTypeId") Long roomTypeId,
            @Param("startDate")LocalDate startDate,
            @Param("endDate")LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );

    @Query("""
        SELECT i.roomType
                FROM Inventory i
                        WHERE i.hotel.hotelId = :hotelId
                                AND i.roomType.activeStatus = true
                                        AND i.date >= :checkInDate
                                                AND i.date < :checkOutDate
                                                        AND i.closed = false
                                                                AND (i.totalCount - i.bookedCount - i.reservedCount) >= :roomsCount
                                        GROUP BY i.roomType
                                        HAVING COUNT(DISTINCT i.date) = :dateCount
        """)
    List<RoomType> findAvailableRoomTypes(
            @Param("hotelId") Long hotelId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate,
            @Param("roomsCount") Integer roomsCount,
            @Param("dateCount") Long dateCount
    );

    List<Inventory> findByHotelAndDateBetween(Hotel hotel, LocalDate startDate, LocalDate endDate);
}
