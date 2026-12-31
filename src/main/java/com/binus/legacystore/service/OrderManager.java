package com.binus.legacystore.service;

import com.binus.legacystore.model.*;
import com.binus.legacystore.payment.*;
import com.binus.legacystore.policy.CorporatePolicy;
import com.binus.legacystore.policy.CustomerTierPolicy;
import com.binus.legacystore.policy.MemberPolicy;
import com.binus.legacystore.policy.RegularPolicy;
import com.binus.legacystore.policy.VipPolicy;
import com.binus.legacystore.shipping.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class OrderManager {

	private List<Order> orders = new ArrayList<>();
	private List<Customer> customers = new ArrayList<>();
	private List<Product> products = new ArrayList<>();

	private DiscountCalculator discountCalculator = new DiscountCalculator();
	private ShippingCalculator shippingCalculator = new ShippingCalculator();
	private PaymentProcessor paymentProcessor = new PaymentProcessor();
	private InventoryManager inventoryManager = new InventoryManager(products);

	private int nextOrderId = 1001;
	private boolean doublePoints = false;

	private EmailService emailService = new EmailService();
	private Logger logger = new Logger("[ORDER]");
	private final Map<CustomerType, CustomerTierPolicy> tierPolicies;

	public OrderManager() {
		this.tierPolicies = new EnumMap<>(CustomerType.class);
		this.tierPolicies.put(CustomerType.REGULAR, new RegularPolicy());
		this.tierPolicies.put(CustomerType.MEMBER, new MemberPolicy());
		this.tierPolicies.put(CustomerType.VIP, new VipPolicy());
		this.tierPolicies.put(CustomerType.CORPORATE, new CorporatePolicy());
	}

	public Order createOrder(int customerId, Map<Integer, Integer> productQuantities, PaymentType paymentType,
			ShippingMethod shippingMethod, String couponCode, boolean isGift, String giftMessage, int redeemedPoints) {
		OrderRequest request = new OrderRequest(customerId, productQuantities, paymentType, shippingMethod, couponCode,
				isGift, giftMessage, redeemedPoints);
		return createOrder(request);
	}

	public Order createOrder(OrderRequest request) {

		Customer customer = findValidCustomer(request.getCustomerId());
		if (customer == null) {
			return null;
		}

		Order order = new Order();
		order.setOrderId(nextOrderId++);
		order.setCustomerId(request.getCustomerId());

		double totalWeight = buildOrderItems(order, request.getProductQuantities());
		if (order.getItems().isEmpty()) {
			logger.log("ERROR: No valid items in order");
			return null;
		}

		double subtotal = order.calculateSubtotal();
		
		if (!validRedeemedPoints(customer, subtotal, request.getRedeemedPoints())) {
			restoreOrderStock(order);
			return null;
		}
		
		double discount = calculateTotalDiscount(customer, subtotal, request.getCouponCode(),
				request.getRedeemedPoints());
		double shipping = calculateFinalShipping(request.getShippingMethod(), totalWeight, request.getCouponCode());
		double tax = (subtotal - discount) * SystemConstants.TAX_RATE;
		double total = subtotal - discount + shipping + tax;

		if (!isKnownPaymentType(request.getPaymentType())) {
			logger.log("Unknown payment type: " + request.getPaymentType());
			return null;
		}

		if (!paymentProcessor.processPayment(request.getPaymentType(), customer, total)) {
			restoreOrderStock(order);
			logger.log("Payment failed for order");
			return null;
		}

		finalizeOrder(order, customer, subtotal, discount, shipping, tax, total, request.getPaymentType(),
				request.getShippingMethod(), request.getCouponCode(), request.isGift(), request.getGiftMessage(), request.getRedeemedPoints());
		return order;
	}

	private boolean validRedeemedPoints(Customer customer, double subtotal, int redeemedPoints) {
		if (redeemedPoints < 0) {
			logger.log("Redeemed points cannot be negative");
			return false;
		}
		if (redeemedPoints > customer.getLoyaltyPoints()) {
			logger.log("Loyalty Points not enough for order");
			return false;
		}
		int maxPoints = getMaxRedeemedPoints(subtotal);
		if (redeemedPoints > maxPoints) {
			logger.log("Maximum Points to be Redeemed Exceeded (Max for this order: " + maxPoints + " points).");
			return false;
		}
		return true;
	}

	private int getMaxRedeemedPoints(double subtotal) {
		return (int) Math.floor((subtotal * SystemConstants.MAXIMUM_SUBTOTAL_RATE)
				/ SystemConstants.TOTAL_CONVERSION_POINTS * SystemConstants.DISCOUNT_PER_POINTS);
	}

	private Customer findValidCustomer(int customerId) {
		Customer customer = findCustomer(customerId);
		if (customer == null) {
			logger.log("ERROR: Customer not found: " + customerId);
			return null;
		}
		if (!customer.isActive()) {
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
			if (!product.isAvailable()) {
				logger.log("Product not available: " + product.getName());
				continue;
			}
			if (!inventoryManager.isInStock(productId, quantity)) {
				logger.log("Insufficient stock for: " + product.getName());
				continue;
			}

			OrderItem item = new OrderItem(productId, product.getName(), quantity, product.getPrice());
			order.addItem(item);

			totalWeight += product.getWeight() * quantity;
			inventoryManager.reduceStock(productId, quantity);
		}
		return totalWeight;
	}

	private double calculateTotalDiscount(Customer customer, double subtotal, String couponCode, int redeemedPoints) {
		return discountCalculator.calculateTotalDiscount(customer, subtotal, couponCode, redeemedPoints);
	}

	private double calculateFinalShipping(ShippingMethod shippingMethod, double totalWeight, String couponCode) {
		if (couponCode != null && couponCode.equals("FREESHIP")) {
			return 0;
		}
		return shippingCalculator.calculateShipping(shippingMethod, totalWeight);
	}

	private boolean isKnownPaymentType(PaymentType paymentType) {
		return paymentType != null;
	}

	private void restoreOrderStock(Order order) {
		for (OrderItem item : order.getItems()) {
			inventoryManager.restoreStock(item.getProductId(), item.getQuantity());
		}
	}

	private void finalizeOrder(Order order, Customer customer, double subtotal, double discount, double shipping,
			double tax, double total, PaymentType paymentType, ShippingMethod shippingMethod, String couponCode,
			boolean isGift, String giftMessage, int redeemedPoints) {
		order.setSubtotal(subtotal);
		order.setDiscount(discount);
		order.setShipping(shipping);
		order.setTax(tax);
		order.setTotal(total);
		order.setPaymentType(paymentType);
		order.setShippingMethod(shippingMethod);
		order.setCouponCode(couponCode);
		order.setStatus(OrderStatus.PAID);
		order.setGift(isGift);
		order.setGiftMessage(giftMessage);

		customer.setTotalSpent(customer.getTotalSpent() + total);
		customer.addOrderHistory(order.getOrderId());
		customer.setLoyaltyPoints(customer.getLoyaltyPoints() - redeemedPoints);
		customer.setTotalPointsRedeemed(customer.getTotalPointsRedeemed() + redeemedPoints);
		int earnedPoints = convertPoints(customer, subtotal);
		customer.setTotalPointsEarned(customer.getTotalPointsEarned() + earnedPoints);
		order.setPointsEarned(earnedPoints);
		order.setPointsRedeemed(redeemedPoints);
		orders.add(order);

		emailService.sendOrderConfirmation(customer, order);
		logger.log("Order created: " + order.getOrderId() + " for " + customer.getName());
	}

	public int convertPoints(Customer c, double subtotal) {
		CustomerTierPolicy policy = tierPolicies.get(c.getCustomerType());
		if (policy == null) {
			policy = tierPolicies.get(CustomerType.REGULAR);
		}

		double rate = policy.getPointsRate();
		if (doublePoints) {
			rate *= SystemConstants.DOUBLE_POINTS_MULTIPLIER;
		}
		int earnedPoints = (int) Math.floor(subtotal / SystemConstants.TOTAL_CONVERSION_POINTS * rate);
		c.setLoyaltyPoints(c.getLoyaltyPoints() + earnedPoints);
		return earnedPoints;
	}

	public void addCustomer(Customer c) {
		customers.add(c);
	}

	public void addProduct(Product p) {
		products.add(p);
	}

	public Customer findCustomer(int customerId) {
		for (Customer c : customers) {
			if (c.getId() == customerId)
				return c;
		}
		return null;
	}

	public Product findProduct(int productId) {
		return inventoryManager.findById(productId);
	}

	public Order findOrder(int orderId) {
		for (Order o : orders) {
			if (o.getOrderId() == orderId)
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
		if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
			logger.log("Cannot cancel order in status: " + order.getStatus());
			return false;
		}

		restoreOrderStock(order);

		Customer c = findCustomer(order.getCustomerId());
		if (c != null) {
			c.setTotalSpent(c.getTotalSpent() - order.getTotal());
			c.setLoyaltyPoints(c.getLoyaltyPoints() - order.getPointsEarned() + order.getPointsRedeemed());
			c.setTotalPointsEarned(c.getTotalPointsEarned() - order.getPointsEarned());
			c.setTotalPointsRedeemed(c.getTotalPointsRedeemed() - order.getPointsRedeemed());
		}

		order.setStatus(OrderStatus.CANCELLED);
		logger.log("Order cancelled: " + orderId);
		return true;
	}

	public boolean shipOrder(int orderId, String trackingNumber) {
		Order order = findOrder(orderId);
		if (order == null)
			return false;
		if (order.getStatus() != OrderStatus.PAID) {
			logger.log("Order not in PAID status: " + orderId);
			return false;
		}
		order.setStatus(OrderStatus.SHIPPED);
		order.setTrackingNumber(trackingNumber);
		order.setShippedDate(new java.util.Date());
		Customer c = findCustomer(order.getCustomerId());
		if (c != null) {
			emailService.sendShipmentNotification(c, order);
		}
		return true;
	}

	public List<Order> getAllOrders() {
		return Collections.unmodifiableList(orders);
	}

	public List<Customer> getAllCustomers() {
		return Collections.unmodifiableList(customers);
	}

	public List<Product> getAllProducts() {
		return Collections.unmodifiableList(products);
	}

	public double getCustomerTotalSpent(int customerId) {
		Customer c = findCustomer(customerId);
		if (c == null)
			return 0;
		double total = 0;
		for (Order o : orders) {
			if (o.getCustomerId() == customerId && o.getStatus() != OrderStatus.CANCELLED) {
				total += o.getTotal();
			}
		}
		return total;
	}

	public boolean isDoublePoints() {
		return doublePoints;
	}

	public void setDoublePoints(boolean doublePoints) {
		this.doublePoints = doublePoints;
	}
}