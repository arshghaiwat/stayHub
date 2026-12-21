package com.maverickTech.stayHub.strategy;

import com.maverickTech.stayHub.entity.Inventory;

import java.math.BigDecimal;

public interface PricingStrategy {

    BigDecimal calculatePrice(Inventory inventory);
}
