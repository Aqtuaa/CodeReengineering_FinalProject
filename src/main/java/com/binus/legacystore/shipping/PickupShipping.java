package com.binus.legacystore.shipping;

import com.binus.legacystore.service.*;

public class PickupShipping implements ShippingStrategy {

	@Override
	public double calculateShippingCost(double totalWeight) {
		return 0;
	}

	@Override
	public int getEstimatedDeliveryDays() {
		return SystemConstants.ESTIMATED_DELIVERY_DAYS_PICKUP;
	}
}
