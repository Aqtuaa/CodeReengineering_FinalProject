package com.binus.legacystore.shipping;

import com.binus.legacystore.service.*;

public class ExpressShipping implements ShippingStrategy {

	@Override
	public double calculateShippingCost(double totalWeight) {
	
		if (totalWeight * SystemConstants.SHIPPING_EXPRESS_RATE < SystemConstants.SHIPPING_EXPRESS_MIN) {
			return SystemConstants.SHIPPING_EXPRESS_MIN;
		}
		return totalWeight * SystemConstants.SHIPPING_EXPRESS_RATE;
	}

	@Override
	public int getEstimatedDeliveryDays() {
		return SystemConstants.ESTIMATED_DELIVERY_DAYS_EXPRESS;
	}

}
