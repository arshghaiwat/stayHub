package com.maverickTech.stayHub.repository;

import com.maverickTech.stayHub.entity.Inventory;
import com.maverickTech.stayHub.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    void deleteByDateAfterAndRoomType(LocalDate date, RoomType roomType);

}
