package com.binus.legacystore;

public class MemberPolicy implements CustomerTierPolicy {

	@Override
	public double calculateDiscount(double subtotal) {
		return subtotal * SystemConstants.MEMBER_DISCOUNT_RATE;
	}
}
