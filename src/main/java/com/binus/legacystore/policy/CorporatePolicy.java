package com.binus.legacystore.policy;

import com.binus.legacystore.service.SystemConstants;

public class CorporatePolicy implements CustomerTierPolicy {

	@Override
	public double calculateDiscount(double subtotal) {
		if (subtotal > SystemConstants.CORPORATE_THRESHOLD_HIGH) {
			return subtotal * SystemConstants.CORPORATE_DISCOUNT_RATE_HIGH;
		}
		return subtotal * SystemConstants.CORPORATE_DISCOUNT_RATE;
	}

	@Override
	public double getPointsRate() {
		return SystemConstants.CORPORATE_CONVERSION_RATE;
	}
}
