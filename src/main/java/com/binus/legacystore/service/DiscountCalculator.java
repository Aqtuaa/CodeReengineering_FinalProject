package com.binus.legacystore.service;

import com.binus.legacystore.model.*;
import com.binus.legacystore.policy.*;

import java.util.EnumMap;
import java.util.Map;

public class DiscountCalculator {

	private final Map<CustomerType, CustomerTierPolicy> tierPolicies;

	public DiscountCalculator() {
		this.tierPolicies = new EnumMap<>(CustomerType.class);
		this.tierPolicies.put(CustomerType.REGULAR, new RegularPolicy());
		this.tierPolicies.put(CustomerType.MEMBER, new MemberPolicy());
		this.tierPolicies.put(CustomerType.VIP, new VipPolicy());
		this.tierPolicies.put(CustomerType.CORPORATE, new CorporatePolicy());
	}

	public double calculateCustomerDiscount(Customer customer, double subtotal) {
		CustomerTierPolicy policy = tierPolicies.get(customer.getCustomerType());
		if (policy == null) {
			return 0;
		}
		return policy.calculateDiscount(subtotal);
	}

	public double calculateCouponDiscount(String couponCode, double subtotal, Customer customer) {
		if (couponCode == null || couponCode.isEmpty())
			return 0;

		if (couponCode.equals("DISKON10")) {
			return subtotal * SystemConstants.DISKON10_COUPON_DISCOUNT_RATE;
		} else if (couponCode.equals("DISKON20")) {
			return subtotal * SystemConstants.DISKON20_COUPON_DISCOUNT_RATE;
		} else if (couponCode.equals("FREESHIP")) {
			return 0;
		} else if (couponCode.equals("NEWUSER")) {
			if (customer.getYearJoined() == java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)) {
				return subtotal * SystemConstants.NEWUSER_COUPON_DISCOUNT_RATE;
			}
			return 0;
		} else if (couponCode.equals("VIPONLY")) {
			if (customer.getCustomerType() == CustomerType.VIP) {
				return subtotal * SystemConstants.VIPONLY_COUPON_DISCOUNT_RATE;
			}
			return 0;
		} else if (couponCode.equals("CORPORATE5")) {
			if (customer.getCustomerType() == CustomerType.CORPORATE) {
				return subtotal * SystemConstants.CORPORATE5_COUPON_DISCOUNT_RATE;
			}
			return 0;
		}
		return 0;
	}
	
	public double calculatePointsDiscount(Customer customer, int redeemedPoints) {
		return redeemedPoints * SystemConstants.DISCOUNT_PER_POINTS;
	}

	public double calculateTotalDiscount(Customer customer, double subtotal, String couponCode, int redeemedPoints) {
		return calculateCustomerDiscount(customer, subtotal) + calculateCouponDiscount(couponCode, subtotal, customer) + calculatePointsDiscount(customer, redeemedPoints);
	}

	public boolean isCouponValid(String couponCode) {
		if (couponCode == null)
			return false;
		return couponCode.equals("DISKON10") || couponCode.equals("DISKON20") || couponCode.equals("FREESHIP")
				|| couponCode.equals("NEWUSER") || couponCode.equals("VIPONLY") || couponCode.equals("CORPORATE5");
	}
}