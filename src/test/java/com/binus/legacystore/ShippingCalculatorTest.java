package com.binus.legacystore;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShippingCalculatorTest {

    private final ShippingCalculator calculator = new ShippingCalculator();

    @Test
    void calculateShipping_respectsMinimumAndWeight() {
        assertEquals(15_000, calculator.calculateShipping("REGULAR", 1.0), 0.01);
        assertEquals(20_000, calculator.calculateShipping("REGULAR", 4.0), 0.01);

        assertEquals(25_000, calculator.calculateShipping("EXPRESS", 1.0), 0.01);
        assertEquals(40_000, calculator.calculateShipping("EXPRESS", 4.0), 0.01);

        assertEquals(50_000, calculator.calculateShipping("OVERNIGHT", 1.0), 0.01);
        assertEquals(80_000, calculator.calculateShipping("OVERNIGHT", 4.0), 0.01);

        assertEquals(0, calculator.calculateShipping("PICKUP", 10.0), 0.01);
    }

    @Test
    void getEstimatedDeliveryDays_returnsExpectedDays() {
        assertEquals(5, calculator.getEstimatedDeliveryDays("REGULAR"));
        assertEquals(2, calculator.getEstimatedDeliveryDays("EXPRESS"));
        assertEquals(1, calculator.getEstimatedDeliveryDays("OVERNIGHT"));
        assertEquals(0, calculator.getEstimatedDeliveryDays("PICKUP"));
        assertEquals(7, calculator.getEstimatedDeliveryDays("OTHER"));
    }
}