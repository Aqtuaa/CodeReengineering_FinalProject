package com.binus.legacystore.policy;

import com.binus.legacystore.service.SystemConstants;

public class MemberPolicy implements CustomerTierPolicy {

	@Override
	public double calculateDiscount(double subtotal) {
		return subtotal * SystemConstants.MEMBER_DISCOUNT_RATE;
	}

	@Override
	public double getPointsRate() {
		return SystemConstants.MEMBER_CONVERSION_RATE;
	}
}
