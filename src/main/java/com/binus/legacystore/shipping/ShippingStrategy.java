package com.binus.legacystore.shipping;

public interface ShippingStrategy {
	double calculateShippingCost(double totalWeight);
	int getEstimatedDeliveryDays();
}
