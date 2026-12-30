package com.binus.legacystore.shipping;

import com.binus.legacystore.service.*;

public class OvernightShipping implements ShippingStrategy {

	@Override
	public double calculateShippingCost(double totalWeight) {
		if (totalWeight * SystemConstants.SHIPPING_OVERNIGHT_RATE < SystemConstants.SHIPPING_OVERNIGHT_MIN) {
			return SystemConstants.SHIPPING_OVERNIGHT_MIN;
		}
		return totalWeight * SystemConstants.SHIPPING_OVERNIGHT_RATE;
	}

	@Override
	public int getEstimatedDeliveryDays() {
		return SystemConstants.ESTIMATED_DELIVERY_DAYS_OVERNIGHT;
	}
}
