package com.binus.legacystore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrderManager {

	public List<Order> orders = new ArrayList<>();
	public List<Customer> customers = new ArrayList<>();
	public List<Product> products = new ArrayList<>();

	private DiscountCalculator discountCalculator = new DiscountCalculator();
	private ShippingCalculator shippingCalculator = new ShippingCalculator();
	private PaymentProcessor paymentProcessor = new PaymentProcessor();
	private InventoryManager inventoryManager = new InventoryManager(products);

	private int nextOrderId = 1001;

	private EmailService emailService = new EmailService();
	private Logger logger = new Logger("[ORDER]");

	public Order createOrder(int customerId, Map<Integer, Integer> productQuantities, String paymentType,
			String shippingMethod, String couponCode, boolean isGift, String giftMessage) {

		Customer customer = findValidCustomer(customerId);
		if (customer == null) {
			return null;
		}

		Order order = new Order();
		order.orderId = nextOrderId++;
		order.customerId = customerId;

		double totalWeight = buildOrderItems(order, productQuantities);
		if (order.items.isEmpty()) {
			logger.log("ERROR: No valid items in order");
			return null;
		}

		double subtotal = calculateSubtotal(order);
		double discount = calculateTotalDiscount(customer, subtotal, couponCode);
		double shipping = calculateFinalShipping(shippingMethod, totalWeight, couponCode);
		double tax = (subtotal - discount) * SystemConstants.TAX_RATE;
		double total = subtotal - discount + shipping + tax;

		if (!isKnownPaymentType(paymentType)) {
			logger.log("Unknown payment type: " + paymentType);
			return null;
		}

		if (!paymentProcessor.processPayment(paymentType, customer, total)) {
			restoreOrderStock(order);
			logger.log("Payment failed for order");
			return null;
		}

		finalizeOrder(order, customer, subtotal, discount, shipping, tax, total, paymentType, shippingMethod,
				couponCode, isGift, giftMessage);
		return order;
	}

	private Customer findValidCustomer(int customerId) {
		Customer customer = findCustomer(customerId);
		if (customer == null) {
			logger.log("ERROR: Customer not found: " + customerId);
			return null;
		}
		if (!customer.isActive) {
			logger.log("ERROR: Customer is inactive");
			return null;
		}
		return customer;
	}

	private double buildOrderItems(Order order, Map<Integer, Integer> productQuantities) {
		double totalWeight = 0;
		for (Map.Entry<Integer, Integer> entry : productQuantities.entrySet()) {
			int productId = entry.getKey();
			int quantity = entry.getValue();

			Product product = findProduct(productId);
			if (product == null) {
				logger.log("Product not found: " + productId);
				continue;
			}
			if (!product.isAvailable) {
				logger.log("Product not available: " + product.name);
				continue;
			}
			if (!inventoryManager.isInStock(productId, quantity)) {
				logger.log("Insufficient stock for: " + product.name);
				continue;
			}

			OrderItem item = new OrderItem();
			item.productId = productId;
			item.productName = product.name;
			item.quantity = quantity;
			item.unitPrice = product.price;
			item.subtotal = product.price * quantity;
			order.items.add(item);

			totalWeight += product.weight * quantity;
			inventoryManager.reduceStock(productId, quantity);
		}
		return totalWeight;
	}

	private double calculateSubtotal(Order order) {
		double subtotal = 0;
		for (OrderItem item : order.items) {
			subtotal += item.subtotal;
		}
		return subtotal;
	}

	private double calculateTotalDiscount(Customer customer, double subtotal, String couponCode) {
		return discountCalculator.calculateTotalDiscount(customer, subtotal, couponCode);
	}

	private double calculateFinalShipping(String shippingMethod, double totalWeight, String couponCode) {
		if (couponCode != null && couponCode.equals("FREESHIP")) {
			return 0;
		}
		return shippingCalculator.calculateShipping(shippingMethod, totalWeight);
	}

	private boolean isKnownPaymentType(String paymentType) {
		return paymentType.equals("CASH") || paymentType.equals("CREDIT_CARD") || paymentType.equals("BANK_TRANSFER")
				|| paymentType.equals("E_WALLET");
	}

	private void restoreOrderStock(Order order) {
		for (OrderItem item : order.items) {
			inventoryManager.restoreStock(item.productId, item.quantity);
		}
	}

	private void finalizeOrder(Order order, Customer customer, double subtotal, double discount, double shipping,
			double tax, double total, String paymentType, String shippingMethod, String couponCode, boolean isGift,
			String giftMessage) {
		order.subtotal = subtotal;
		order.discount = discount;
		order.shipping = shipping;
		order.tax = tax;
		order.total = total;
		order.paymentType = paymentType;
		order.shippingMethod = shippingMethod;
		order.couponCode = couponCode;
		order.status = "PAID";
		order.isGift = isGift;
		order.giftMessage = giftMessage;

		customer.totalSpent += total;
		customer.orderHistory.add(order.orderId);
		orders.add(order);

		emailService.sendOrderConfirmation(customer, order);
		logger.log("Order created: " + order.orderId + " for " + customer.name);
	}

	public void addCustomer(Customer c) {
		customers.add(c);
	}

	public void addProduct(Product p) {
		products.add(p);
	}

	public Customer findCustomer(int customerId) {
		for (Customer c : customers) {
			if (c.id == customerId)
				return c;
		}
		return null;
	}

	public Product findProduct(int productId) {
		return inventoryManager.findById(productId);
	}

	public Order findOrder(int orderId) {
		for (Order o : orders) {
			if (o.orderId == orderId)
				return o;
		}
		return null;
	}

	public boolean cancelOrder(int orderId) {
		Order order = findOrder(orderId);
		if (order == null) {
			logger.log("Order not found: " + orderId);
			return false;
		}
		if (order.status.equals("SHIPPED") || order.status.equals("DELIVERED")) {
			logger.log("Cannot cancel order in status: " + order.status);
			return false;
		}

		restoreOrderStock(order);

		Customer c = findCustomer(order.customerId);
		if (c != null) {
			c.totalSpent -= order.total;
		}

		order.status = "CANCELLED";
		logger.log("Order cancelled: " + orderId);
		return true;
	}

	public boolean shipOrder(int orderId, String trackingNumber) {
		Order order = findOrder(orderId);
		if (order == null)
			return false;
		if (!order.status.equals("PAID")) {
			logger.log("Order not in PAID status: " + orderId);
			return false;
		}
		order.status = "SHIPPED";
		order.trackingNumber = trackingNumber;
		order.shippedDate = new java.util.Date();
		Customer c = findCustomer(order.customerId);
		if (c != null) {
			emailService.sendShipmentNotification(c, order);
		}
		return true;
	}

	public List<Order> getAllOrders() {
		return orders;
	}

	public List<Customer> getAllCustomers() {
		return customers;
	}

	public List<Product> getAllProducts() {
		return products;
	}

	public double getCustomerTotalSpent(int customerId) {
		Customer c = findCustomer(customerId);
		if (c == null)
			return 0;
		double total = 0;
		for (Order o : orders) {
			if (o.customerId == customerId && !o.status.equals("CANCELLED")) {
				total += o.total;
			}
		}
		return total;
	}
}