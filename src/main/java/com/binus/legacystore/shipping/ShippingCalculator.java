package com.binus.legacystore.shipping;

import com.binus.legacystore.model.*;
import com.binus.legacystore.service.*;

import java.util.EnumMap;
import java.util.Map;

public class ShippingCalculator {

	private final Map<ShippingMethod, ShippingStrategy> shippingStrategies;

	public ShippingCalculator() {
		this.shippingStrategies = new EnumMap<>(ShippingMethod.class);
		this.shippingStrategies.put(ShippingMethod.REGULAR, new RegularShipping());
		this.shippingStrategies.put(ShippingMethod.EXPRESS, new ExpressShipping());
		this.shippingStrategies.put(ShippingMethod.OVERNIGHT, new OvernightShipping());
		this.shippingStrategies.put(ShippingMethod.PICKUP, new PickupShipping());
	}

	public double calculateShipping(ShippingMethod method, double totalWeight) {
		ShippingStrategy strategy = shippingStrategies.get(method);
		if (strategy == null) {
			strategy = shippingStrategies.get(ShippingMethod.REGULAR);
		}
		return strategy.calculateShippingCost(totalWeight);
	}

	public double calculateShippingForOrder(Order order, java.util.List<Product> productCatalog) {
		double totalWeight = 0;
		for (OrderItem item : order.getItems()) {
			for (Product p : productCatalog) {
				if (p.getProductId() == item.getProductId()) {
					totalWeight += p.getWeight() * item.getQuantity();
					break;
				}
			}
		}
		return calculateShipping(order.getShippingMethod(), totalWeight);
	}

	public double calculateShippingDetailed(ShippingMethod method, double weight, String originCity, String destCity,
			String destCountry, boolean expedited, boolean insurance, double declaredValue) {
		double base = calculateShipping(method, weight);

		if (!"Indonesia".equalsIgnoreCase(destCountry)) {
			base = base * 3;
		}

		if (originCity != null && originCity.equalsIgnoreCase(destCity)) {
			base = base * 0.8;
		}

		if (expedited) {
			base = base * 1.5;
		}

		if (insurance) {
			base = base + (declaredValue * 0.01);
		}

		return base;
	}

	public int getEstimatedDeliveryDays(ShippingMethod method) {
		ShippingStrategy strategy = shippingStrategies.get(method);
		if (strategy == null) {
			return SystemConstants.ESTIMATED_DELIVERY_DAYS_DEFAULT;
		}
		return strategy.getEstimatedDeliveryDays();
	}
}
