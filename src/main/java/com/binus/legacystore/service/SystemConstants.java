package com.binus.legacystore.service;

public class SystemConstants {

	public static final int CUSTOMER_REGULAR = 1;
	public static final int CUSTOMER_MEMBER = 2;
	public static final int CUSTOMER_VIP = 3;
	public static final int CUSTOMER_CORPORATE = 4;

	public static final int CATEGORY_ELECTRONICS = 1;
	public static final int CATEGORY_BOOKS = 2;
	public static final int CATEGORY_CLOTHING = 3;
	public static final int CATEGORY_FOOD = 4;
	public static final int CATEGORY_OTHER = 5;

	public static final double TAX_RATE = 0.11;

	public static final double VIP_THRESHOLD_HIGH = 1000000;
	public static final double CORPORATE_THRESHOLD_HIGH = 5000000;

	public static final int MAX_CART_ITEMS = 100;
	public static final int MAX_RETRY_ATTEMPTS = 3;
	public static final String DEFAULT_TIMEZONE = "Asia/Jakarta";
	public static final boolean ENABLE_AUDIT_LOG = true;
	public static final int CACHE_TTL_SECONDS = 3600;

	public static final boolean FEATURE_LOYALTY_ENABLED = false;
	public static final boolean FEATURE_GIFT_WRAP = false;
	public static final boolean FEATURE_MULTI_CURRENCY = false;

	public static final double REGULAR_DISCOUNT_RATE = 0;
	public static final double MEMBER_DISCOUNT_RATE = 0.05;
	public static final double VIP_DISCOUNT_RATE = 0.1;
	public static final double VIP_DISCOUNT_RATE_HIGH = 0.15;
	public static final double CORPORATE_DISCOUNT_RATE = 0.08;
	public static final double CORPORATE_DISCOUNT_RATE_HIGH = 0.12;

	public static final double DISKON10_COUPON_DISCOUNT_RATE = 0.1;
	public static final double DISKON20_COUPON_DISCOUNT_RATE = 0.2;
	public static final double NEWUSER_COUPON_DISCOUNT_RATE = 0.15;
	public static final double VIPONLY_COUPON_DISCOUNT_RATE = 0.25;
	public static final double CORPORATE5_COUPON_DISCOUNT_RATE = 0.05;
	
	public static final double SHIPPING_REGULAR_RATE = 5000;
	public static final double SHIPPING_REGULAR_MIN = 15000;
	public static final double SHIPPING_EXPRESS_RATE = 10000;
	public static final double SHIPPING_EXPRESS_MIN = 25000;
	public static final double SHIPPING_OVERNIGHT_RATE = 20000;
	public static final double SHIPPING_OVERNIGHT_MIN = 50000;

	public static final double CREDIT_CARD_LIMIT = 100000000;
	public static final double E_WALLET_LIMIT = 20000000;
	
	public static final int ESTIMATED_DELIVERY_DAYS_REGULAR = 5;
	public static final int ESTIMATED_DELIVERY_DAYS_EXPRESS = 2;
	public static final int ESTIMATED_DELIVERY_DAYS_OVERNIGHT = 1;
	public static final int ESTIMATED_DELIVERY_DAYS_PICKUP = 0;
	public static final int ESTIMATED_DELIVERY_DAYS_DEFAULT = 7;
	
	public static final double TOTAL_CONVERSION_POINTS = 10000;
	public static final double REGULAR_CONVERSION_RATE = 1; 
	public static final double MEMBER_CONVERSION_RATE = 1.5; 
	public static final double VIP_CONVERSION_RATE = 2; 
	public static final double CORPORATE_CONVERSION_RATE = 1.2; 
	
	public static final double DOUBLE_POINTS_MULTIPLIER = 2; 
	public static final double MAXIMUM_SUBTOTAL_RATE = 0.5;
	public static final double DISCOUNT_PER_POINTS = 100;
	
}
