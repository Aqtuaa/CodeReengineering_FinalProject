package com.binus.legacystore;

import com.binus.legacystore.model.*;
import com.binus.legacystore.service.*;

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

		regular = new Customer(1, "Alice", "alice@mail.com", CustomerType.REGULAR);
		member = new Customer(2, "Bob", "bob@mail.com", CustomerType.MEMBER);
		vip = new Customer(3, "Carol", "carol@mail.com", CustomerType.VIP);
		corporate = new Customer(4, "Corp Inc", "corp@mail.com", CustomerType.CORPORATE);
		inactive = new Customer(5, "Eve", "eve@mail.com", CustomerType.REGULAR);
		inactive.setActive(false);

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
		assertNull(manager.createOrder(999, singleItem(102, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0));
		assertNull(manager.createOrder(5, singleItem(102, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0));
		assertNull(manager.createOrder(1, singleItem(102, 99), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0));
	}

	@Test
	void createOrder_customerTypeDiscounts_matchLegacyRules() {
		Order regOrder = manager.createOrder(1, singleItem(102, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		assertEquals(0, regOrder.getDiscount());
		assertEquals(111_000, regOrder.getTotal());

		Order memOrder = manager.createOrder(2, singleItem(102, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		assertEquals(5_000, memOrder.getDiscount());
		assertEquals(105_450, memOrder.getTotal());

		Order vipHigh = manager.createOrder(3, singleItem(101, 2), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		assertEquals(300_000, vipHigh.getDiscount());

		Order corpHigh = manager.createOrder(4, singleItem(101, 6), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		assertEquals(720_000, corpHigh.getDiscount());
	}

	@Test
	void createOrder_couponAndShipping_calculateCorrectly() {
		Order d10 = manager.createOrder(1, singleItem(102, 1), PaymentType.CASH, ShippingMethod.REGULAR, "DISKON10", false, null, 0);
		assertEquals(10_000, d10.getDiscount());
		assertEquals(15_000, d10.getShipping());

		Order freeship = manager.createOrder(1, singleItem(102, 1), PaymentType.CASH, ShippingMethod.EXPRESS, "FREESHIP", false, null, 0);
		assertEquals(0, freeship.getShipping(), 0.01);
	}

	@Test
	void createOrder_paymentOverLimit_returnsNullAndRestoresStock() {
		assertNull(manager.createOrder(1, singleItem(103, 1), PaymentType.E_WALLET, ShippingMethod.PICKUP, null, false, null, 0));
		assertEquals(10, server.getStockQuantity());

		assertNull(manager.createOrder(1, singleItem(103, 4), PaymentType.CREDIT_CARD, ShippingMethod.PICKUP, null, false, null, 0));
		assertEquals(10, server.getStockQuantity());
	}

	@Test
	void createOrder_unknownPaymentType_doesNotRestoreStock_legacyBug() {
		// Mengunci bug legacy: paymentType tidak dikenal tidak mengembalikan stok
		assertNull(manager.createOrder(1, singleItem(102, 1), null, ShippingMethod.PICKUP, null, false, null, 0));
		assertEquals(9, mouse.getStockQuantity());
	}

	@Test
	void createOrder_success_updatesCustomerAndStock() {
		Order order = manager.createOrder(1, singleItem(102, 2), PaymentType.CASH, ShippingMethod.PICKUP, null, true, "Gift", 0);

		assertNotNull(order);
		assertEquals(OrderStatus.PAID, order.getStatus());
		assertEquals(8, mouse.getStockQuantity());
		assertEquals(order.getTotal(), regular.getTotalSpent(), 0.01);
		assertTrue(regular.getOrderHistory().contains(order.getOrderId()));
	}

	@Test
	void cancelOrder_paidOrderRestoresStock_shippedOrderRejected() {
		Order order = manager.createOrder(1, singleItem(102, 2), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		assertTrue(manager.cancelOrder(order.getOrderId()));
		assertEquals(OrderStatus.CANCELLED, order.getStatus());
		assertEquals(10, mouse.getStockQuantity());
		assertEquals(0, regular.getTotalSpent(), 0.01);

		Order shipped = manager.createOrder(1, singleItem(102, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		assertTrue(manager.shipOrder(shipped.getOrderId(), "TRK-001"));
		assertFalse(manager.cancelOrder(shipped.getOrderId()));
	}

	@Test
	void getCustomerTotalSpent_excludesCancelledOrders() {
		Order paid = manager.createOrder(1, singleItem(102, 1), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		Order cancelled = manager.createOrder(1, singleItem(102, 2), PaymentType.CASH, ShippingMethod.PICKUP, null, false, null, 0);
		manager.cancelOrder(cancelled.getOrderId());

		assertEquals(paid.getTotal(), manager.getCustomerTotalSpent(1), 0.01);
	}
}