package com.binus.legacystore;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OrderManagerTest {

	private OrderManager manager;
	private Customer regular;
	private Customer member;
	private Customer vip;
	private Customer corporate;
	private Customer inactive;

	private Product laptop;
	private Product mouse;
	private Product server;

	@BeforeEach
	void setUp() {
		manager = new OrderManager();

		regular = new Customer(1, "Alice", "alice@mail.com", 1);
		member = new Customer(2, "Bob", "bob@mail.com", 2);
		vip = new Customer(3, "Carol", "carol@mail.com", 3);
		corporate = new Customer(4, "Corp Inc", "corp@mail.com", 4);
		inactive = new Customer(5, "Eve", "eve@mail.com", 1);
		inactive.isActive = false;

		manager.addCustomer(regular);
		manager.addCustomer(member);
		manager.addCustomer(vip);
		manager.addCustomer(corporate);
		manager.addCustomer(inactive);

		laptop = new Product(101, "Laptop", 1_000_000, 1, 2.0, 10);
		mouse = new Product(102, "Mouse", 100_000, 1, 0.5, 10);
		server = new Product(103, "Server", 30_000_000, 1, 5.0, 10);

		manager.addProduct(laptop);
		manager.addProduct(mouse);
		manager.addProduct(server);
	}

	private Map<Integer, Integer> singleItem(int productId, int qty) {
		Map<Integer, Integer> items = new HashMap<>();
		items.put(productId, qty);
		return items;
	}

	@Test
	void createOrder_invalidCustomerOrItems_returnsNull() {
		assertNull(manager.createOrder(999, singleItem(102, 1), "CASH", "PICKUP", null, false, null));
		assertNull(manager.createOrder(5, singleItem(102, 1), "CASH", "PICKUP", null, false, null));
		assertNull(manager.createOrder(1, singleItem(102, 99), "CASH", "PICKUP", null, false, null));
	}

	@Test
	void createOrder_customerTypeDiscounts_matchLegacyRules() {
		Order regOrder = manager.createOrder(1, singleItem(102, 1), "CASH", "PICKUP", null, false, null);
		assertEquals(0, regOrder.discount);
		assertEquals(111_000, regOrder.total);

		Order memOrder = manager.createOrder(2, singleItem(102, 1), "CASH", "PICKUP", null, false, null);
		assertEquals(5_000, memOrder.discount);
		assertEquals(105_450, memOrder.total);

		Order vipHigh = manager.createOrder(3, singleItem(101, 2), "CASH", "PICKUP", null, false, null);
		assertEquals(300_000, vipHigh.discount);

		Order corpHigh = manager.createOrder(4, singleItem(101, 6), "CASH", "PICKUP", null, false, null);
		assertEquals(720_000, corpHigh.discount);
	}

	@Test
	void createOrder_couponAndShipping_calculateCorrectly() {
		Order d10 = manager.createOrder(1, singleItem(102, 1), "CASH", "REGULAR", "DISKON10", false, null);
		assertEquals(10_000, d10.discount);
		assertEquals(15_000, d10.shipping);

		Order freeship = manager.createOrder(1, singleItem(102, 1), "CASH", "EXPRESS", "FREESHIP", false, null);
		assertEquals(0, freeship.shipping, 0.01);
	}

	@Test
	void createOrder_paymentOverLimit_returnsNullAndRestoresStock() {
		assertNull(manager.createOrder(1, singleItem(103, 1), "E_WALLET", "PICKUP", null, false, null));
		assertEquals(10, server.stockQuantity);

		assertNull(manager.createOrder(1, singleItem(103, 4), "CREDIT_CARD", "PICKUP", null, false, null));
		assertEquals(10, server.stockQuantity);
	}

	@Test
	void createOrder_unknownPaymentType_doesNotRestoreStock_legacyBug() {
		// Mengunci bug legacy: paymentType tidak dikenal tidak mengembalikan stok
		assertNull(manager.createOrder(1, singleItem(102, 1), "CRYPTO", "PICKUP", null, false, null));
		assertEquals(9, mouse.stockQuantity);
	}

	@Test
	void createOrder_success_updatesCustomerAndStock() {
		Order order = manager.createOrder(1, singleItem(102, 2), "CASH", "PICKUP", null, true, "Gift");

		assertNotNull(order);
		assertEquals("PAID", order.status);
		assertEquals(8, mouse.stockQuantity);
		assertEquals(order.total, regular.totalSpent, 0.01);
		assertTrue(regular.orderHistory.contains(order.orderId));
	}

	@Test
	void cancelOrder_paidOrderRestoresStock_shippedOrderRejected() {
		Order order = manager.createOrder(1, singleItem(102, 2), "CASH", "PICKUP", null, false, null);
		assertTrue(manager.cancelOrder(order.orderId));
		assertEquals("CANCELLED", order.status);
		assertEquals(10, mouse.stockQuantity);
		assertEquals(0, regular.totalSpent, 0.01);

		Order shipped = manager.createOrder(1, singleItem(102, 1), "CASH", "PICKUP", null, false, null);
		assertTrue(manager.shipOrder(shipped.orderId, "TRK-001"));
		assertFalse(manager.cancelOrder(shipped.orderId));
	}

	@Test
	void getCustomerTotalSpent_excludesCancelledOrders() {
		Order paid = manager.createOrder(1, singleItem(102, 1), "CASH", "PICKUP", null, false, null);
		Order cancelled = manager.createOrder(1, singleItem(102, 2), "CASH", "PICKUP", null, false, null);
		manager.cancelOrder(cancelled.orderId);

		assertEquals(paid.total, manager.getCustomerTotalSpent(1), 0.01);
	}
}