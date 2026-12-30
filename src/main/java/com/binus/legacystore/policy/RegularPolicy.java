package com.binus.legacystore.policy;

import com.binus.legacystore.service.SystemConstants;

public class RegularPolicy implements CustomerTierPolicy {

	@Override
	public double calculateDiscount(double subtotal) {
		return subtotal * SystemConstants.REGULAR_DISCOUNT_RATE;
	}

	@Override
	public double getPointsRate() {
		return SystemConstants.REGULAR_CONVERSION_RATE;
	}
}
