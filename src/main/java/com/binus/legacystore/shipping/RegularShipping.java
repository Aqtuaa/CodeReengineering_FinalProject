package com.binus.legacystore.shipping;

import com.binus.legacystore.service.*;

public class RegularShipping implements ShippingStrategy {

	@Override
	public double calculateShippingCost(double totalWeight) {
		if (totalWeight * SystemConstants.SHIPPING_REGULAR_RATE < SystemConstants.SHIPPING_REGULAR_MIN) {
			return SystemConstants.SHIPPING_REGULAR_MIN;
		}
		return totalWeight * SystemConstants.SHIPPING_REGULAR_RATE;
	}

	@Override
	public int getEstimatedDeliveryDays() {
		return SystemConstants.ESTIMATED_DELIVERY_DAYS_REGULAR;
	}

}
