package com.binus.legacystore;

public interface ShippingStrategy {
	double calculateShippingCost(double totalWeight);
	int getEstimatedDeliveryDays();
}
