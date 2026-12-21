package com.maverickTech.stayHub.strategy;

import com.maverickTech.stayHub.entity.Inventory;

import java.math.BigDecimal;

public class BasePricingStrategy implements PricingStrategy{

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        return inventory.getRoomType().getBasePrice();
    }
}
