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
		manager.createOrder(1, Collections.singletonMap(101, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		assertEquals(12, regular.getLoyaltyPoints());

		manager.createOrder(2, Collections.singletonMap(102, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		assertEquals(15, member.getLoyaltyPoints());

		manager.createOrder(3, Collections.singletonMap(103, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		assertEquals(250, vip.getLoyaltyPoints());

		manager.createOrder(4, Collections.singletonMap(102, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		assertEquals(12, corporate.getLoyaltyPoints());
	}
	
	@Test
	void doublePointsDays_doublesEarningRateForAllCustomerTypes() {
		manager.setDoublePoints(true);

		manager.createOrder(1, Collections.singletonMap(101, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		assertEquals(25, regular.getLoyaltyPoints());

		manager.createOrder(2, Collections.singletonMap(102, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		assertEquals(30, member.getLoyaltyPoints());
	}
	
	@Test
	void redeemPoints_appliesDiscountAndDeductsBalance() {
		// Subtotal 200_000 -> maks 1_000 poin (Rp 100_000), REGULAR tanpa diskon customer
		regular.setLoyaltyPoints(1_500);

		OrderRequest req = new OrderRequest(
				1, Collections.singletonMap(102, 2), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 1_000);
		Order order = manager.createOrder(req);

		assertNotNull(order);
		assertEquals(100_000, order.getDiscount(), 0.01);
		assertEquals(500 + 20, regular.getLoyaltyPoints()); // sisa 500 + dapat 20 poin dari subtotal 200_000
	}

	@Test
	void redeemPoints_invalidOrOverMax_returnsNullAndKeepsBalance() {
		regular.setLoyaltyPoints(1_500);

		// Melebihi 50% subtotal (maks 1_000)
		OrderRequest overMax = new OrderRequest(
				1, Collections.singletonMap(102, 2), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 1_100);
		assertNull(manager.createOrder(overMax));
		assertEquals(1_500, regular.getLoyaltyPoints());

		// Melebihi saldo customer
		regular.setLoyaltyPoints(200);
		OrderRequest overBalance = new OrderRequest(
				1, Collections.singletonMap(102, 2), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 500);
		assertNull(manager.createOrder(overBalance));
		assertEquals(200, regular.getLoyaltyPoints());
	}

	@Test
	void redeemPoints_failedPayment_restoresPoints() {
		regular.setLoyaltyPoints(1_000);
		manager.addProduct(new Product(104, "Server", 30_000_000, 1, 5.0, 5));

		OrderRequest req = new OrderRequest(
				1, Collections.singletonMap(104, 1), PaymentType.E_WALLET, ShippingMethod.PICKUP, null, false, null, 500);
		assertNull(manager.createOrder(req));
		assertEquals(1_000, regular.getLoyaltyPoints());
	}

	@Test
	void cancelOrder_revokesEarnedPointsAndRestoresRedeemedPoints() {
		regular.setLoyaltyPoints(1_500);

		OrderRequest req = new OrderRequest(
				1, Collections.singletonMap(102, 2), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 1_000);
		Order order = manager.createOrder(req);
		assertEquals(520, regular.getLoyaltyPoints());

		assertTrue(manager.cancelOrder(order.getOrderId()));
		assertEquals(1_500, regular.getLoyaltyPoints());
	}
}