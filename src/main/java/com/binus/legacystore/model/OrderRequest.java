package com.binus.legacystore.model;

import java.util.Map;

public class OrderRequest {
	private final int customerId;
	private final Map<Integer, Integer> productQuantities;
	private final PaymentType paymentType;
	private final ShippingMethod shippingMethod;
	private final String couponCode;
	private final boolean isGift;
	private final String giftMessage;
	private final int redeemedPoints;

	public OrderRequest(int customerId, Map<Integer, Integer> productQuantities, PaymentType paymentType,
			ShippingMethod shippingMethod, String couponCode, boolean isGift, String giftMessage, int redeemedPoints) {
		this.customerId = customerId;
		this.productQuantities = productQuantities;
		this.paymentType = paymentType;
		this.shippingMethod = shippingMethod;
		this.couponCode = couponCode;
		this.isGift = isGift;
		this.giftMessage = giftMessage;
		this.redeemedPoints = redeemedPoints;
	}

	public int getCustomerId() {
		return customerId;
	}

	public Map<Integer, Integer> getProductQuantities() {
		return productQuantities;
	}

	public PaymentType getPaymentType() {
		return paymentType;
	}

	public ShippingMethod getShippingMethod() {
		return shippingMethod;
	}

	public String getCouponCode() {
		return couponCode;
	}

	public boolean isGift() {
		return isGift;
	}

	public String getGiftMessage() {
		return giftMessage;
	}

	public int getRedeemedPoints() {
		return redeemedPoints;
	}

}
