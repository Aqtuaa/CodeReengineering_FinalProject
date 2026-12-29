package com.binus.legacystore;

public class RegularPolicy implements CustomerTierPolicy {

	@Override
	public double calculateDiscount(double subtotal) {
		return subtotal * SystemConstants.REGULAR_DISCOUNT_RATE;
	}
}
