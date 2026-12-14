package com.maverickTech.stayHub.service;

import com.maverickTech.stayHub.entity.Inventory;
import com.maverickTech.stayHub.entity.RoomType;
import com.maverickTech.stayHub.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService{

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
    public void deleteFutureInventories(RoomType roomType) {
        LocalDate today = LocalDate.now();
        inventoryRepository.deleteByDateAfterAndRoomType(today, roomType);
    }


}
