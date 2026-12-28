package com.binus.legacystore;

public class DiscountCalculator {

	public double calculateCustomerDiscount(Customer customer, double subtotal) {
		double discount = 0;
		if (customer.getCustomerType() == SystemConstants.CUSTOMER_REGULAR) {
			discount = subtotal * SystemConstants.REGULAR_DISCOUNT_RATE;
		} else if (customer.getCustomerType() == SystemConstants.CUSTOMER_MEMBER) {
			discount = subtotal * SystemConstants.MEMBER_DISCOUNT_RATE;
		} else if (customer.getCustomerType() == SystemConstants.CUSTOMER_VIP) {
			discount = subtotal * SystemConstants.VIP_DISCOUNT_RATE;
			if (subtotal > SystemConstants.VIP_THRESHOLD_HIGH) {
				discount = subtotal * SystemConstants.VIP_DISCOUNT_RATE_HIGH;
			}
		} else if (customer.getCustomerType() == SystemConstants.CUSTOMER_CORPORATE) {
			discount = subtotal * SystemConstants.CORPORATE_DISCOUNT_RATE;
			if (subtotal > SystemConstants.CORPORATE_THRESHOLD_HIGH) {
				discount = subtotal * SystemConstants.CORPORATE_DISCOUNT_RATE_HIGH;
			}
		}
		return discount;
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
			if (customer.getCustomerType() == SystemConstants.CUSTOMER_VIP) {
				return subtotal * SystemConstants.VIPONLY_COUPON_DISCOUNT_RATE;
			}
			return 0;
		} else if (couponCode.equals("CORPORATE5")) {
			if (customer.getCustomerType() == SystemConstants.CUSTOMER_CORPORATE) {
				return subtotal * SystemConstants.CORPORATE5_COUPON_DISCOUNT_RATE;
			}
			return 0;
		}
		return 0;
	}

	public double calculateTotalDiscount(Customer customer, double subtotal, String couponCode) {
		return calculateCustomerDiscount(customer, subtotal) + calculateCouponDiscount(couponCode, subtotal, customer);
	}

	public boolean isCouponValid(String couponCode) {
		if (couponCode == null)
			return false;
		return couponCode.equals("DISKON10") || couponCode.equals("DISKON20") || couponCode.equals("FREESHIP")
				|| couponCode.equals("NEWUSER") || couponCode.equals("VIPONLY") || couponCode.equals("CORPORATE5");
	}
}
