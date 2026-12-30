package com.binus.legacystore;

import com.binus.legacystore.model.*;
import com.binus.legacystore.shipping.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShippingCalculatorTest {

	private final ShippingCalculator calculator = new ShippingCalculator();

	@Test
	void calculateShipping_respectsMinimumAndWeight() {
		assertEquals(15_000, calculator.calculateShipping(ShippingMethod.REGULAR, 1.0), 0.01);
		assertEquals(20_000, calculator.calculateShipping(ShippingMethod.REGULAR, 4.0), 0.01);

		assertEquals(25_000, calculator.calculateShipping(ShippingMethod.EXPRESS, 1.0), 0.01);
		assertEquals(40_000, calculator.calculateShipping(ShippingMethod.EXPRESS, 4.0), 0.01);

		assertEquals(50_000, calculator.calculateShipping(ShippingMethod.OVERNIGHT, 1.0), 0.01);
		assertEquals(80_000, calculator.calculateShipping(ShippingMethod.OVERNIGHT, 4.0), 0.01);

		assertEquals(0, calculator.calculateShipping(ShippingMethod.PICKUP, 10.0), 0.01);
	}

	@Test
	void getEstimatedDeliveryDays_returnsExpectedDays() {
		assertEquals(5, calculator.getEstimatedDeliveryDays(ShippingMethod.REGULAR));
		assertEquals(2, calculator.getEstimatedDeliveryDays(ShippingMethod.EXPRESS));
		assertEquals(1, calculator.getEstimatedDeliveryDays(ShippingMethod.OVERNIGHT));
		assertEquals(0, calculator.getEstimatedDeliveryDays(ShippingMethod.PICKUP));
		assertEquals(7, calculator.getEstimatedDeliveryDays(null));
	}
}