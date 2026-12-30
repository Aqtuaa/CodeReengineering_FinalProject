package com.binus.legacystore.policy;

import com.binus.legacystore.service.SystemConstants;

public class VipPolicy implements CustomerTierPolicy {

	@Override
	public double calculateDiscount(double subtotal) {
		if (subtotal > SystemConstants.VIP_THRESHOLD_HIGH) {
			return subtotal * SystemConstants.VIP_DISCOUNT_RATE_HIGH;
		}
		return subtotal * SystemConstants.VIP_DISCOUNT_RATE;
	}

	@Override
	public double getPointsRate() {
		return SystemConstants.VIP_CONVERSION_RATE;
	}
}
