package com.binus.legacystore;

import com.binus.legacystore.model.*;
import com.binus.legacystore.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class LoyaltyProgramTest {

	private OrderManager manager;
	private Customer regular;
	private Customer member;
	private Customer vip;
	private Customer corporate;

	@BeforeEach
	void setUp() {
		manager = new OrderManager();

		regular = new Customer(1, "Alice", "alice@mail.com", CustomerType.REGULAR);
		member = new Customer(2, "Bob", "bob@mail.com", CustomerType.MEMBER);
		vip = new Customer(3, "Carol", "carol@mail.com", CustomerType.VIP);
		corporate = new Customer(4, "Corp Inc", "corp@mail.com", CustomerType.CORPORATE);

		manager.addCustomer(regular);
		manager.addCustomer(member);
		manager.addCustomer(vip);
		manager.addCustomer(corporate);

		manager.addProduct(new Product(101, "Item125k", 125_000, 1, 1.0, 10));
		manager.addProduct(new Product(102, "Item100k", 100_000, 1, 1.0, 10));
		manager.addProduct(new Product(103, "Item1250k", 1_250_000, 1, 1.0, 10));
	}

	@Test
	void newCustomer_startsWithZeroLoyaltyPoints() {
		assertEquals(0, regular.getLoyaltyPoints());
	}

	@Test
	void paidOrder_awardsPointsBasedOnSubtotalAndCustomerType() {
		manager.createOrder(1, Collections.singletonMap(101, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null);
		assertEquals(12, regular.getLoyaltyPoints());

		manager.createOrder(2, Collections.singletonMap(102, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null);
		assertEquals(15, member.getLoyaltyPoints());

		manager.createOrder(3, Collections.singletonMap(103, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null);
		assertEquals(250, vip.getLoyaltyPoints());

		manager.createOrder(4, Collections.singletonMap(102, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null);
		assertEquals(12, corporate.getLoyaltyPoints());
	}
	
	@Test
	void doublePointsDays_doublesEarningRateForAllCustomerTypes() {
		manager.setDoublePoints(true);

		manager.createOrder(1, Collections.singletonMap(101, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null);
		assertEquals(25, regular.getLoyaltyPoints());

		manager.createOrder(2, Collections.singletonMap(102, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null);
		assertEquals(30, member.getLoyaltyPoints());
	}
}