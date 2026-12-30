package com.binus.legacystore;

import com.binus.legacystore.model.*;
import com.binus.legacystore.service.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DiscountCalculatorTest {

    private final DiscountCalculator calculator = new DiscountCalculator();
    private final Customer regular = new Customer(1, "Alice", "a@mail.com", CustomerType.REGULAR);
    private final Customer member = new Customer(2, "Bob", "b@mail.com", CustomerType.MEMBER);
    private final Customer vip = new Customer(3, "Carol", "c@mail.com", CustomerType.VIP);
    private final Customer corporate = new Customer(4, "Corp", "d@mail.com", CustomerType.CORPORATE);

    @Test
    void calculateCustomerDiscount_respectsTypeAndThresholds() {
        assertEquals(0, calculator.calculateCustomerDiscount(regular, 100_000), 0.01);
        assertEquals(5_000, calculator.calculateCustomerDiscount(member, 100_000), 0.01);

        assertEquals(100_000, calculator.calculateCustomerDiscount(vip, 1_000_000), 0.01);
        assertEquals(300_000, calculator.calculateCustomerDiscount(vip, 2_000_000), 0.01);

        assertEquals(400_000, calculator.calculateCustomerDiscount(corporate, 5_000_000), 0.01);
        assertEquals(720_000, calculator.calculateCustomerDiscount(corporate, 6_000_000), 0.01);
    }

    @Test
    void calculateCouponDiscount_andTotalDiscount() {
        assertEquals(10_000, calculator.calculateCouponDiscount("DISKON10", 100_000, regular), 0.01);
        assertEquals(20_000, calculator.calculateCouponDiscount("DISKON20", 100_000, regular), 0.01);
        assertEquals(0, calculator.calculateCouponDiscount("FREESHIP", 100_000, regular), 0.01);

        assertEquals(25_000, calculator.calculateCouponDiscount("VIPONLY", 100_000, vip), 0.01);
        assertEquals(0, calculator.calculateCouponDiscount("VIPONLY", 100_000, regular), 0.01);

        assertEquals(5_000, calculator.calculateCouponDiscount("CORPORATE5", 100_000, corporate), 0.01);
        assertEquals(0, calculator.calculateCouponDiscount("CORPORATE5", 100_000, regular), 0.01);

        assertEquals(500_000, calculator.calculateTotalDiscount(vip, 2_000_000, "DISKON10", 0), 0.01);
    }
}