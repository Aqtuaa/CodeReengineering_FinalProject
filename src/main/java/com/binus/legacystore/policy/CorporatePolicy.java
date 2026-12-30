package com.binus.legacystore.policy;

import com.binus.legacystore.model.Customer;
import com.binus.legacystore.service.*;

public class CorporatePolicy implements CustomerTierPolicy {

	@Override
	public double calculateDiscount(double subtotal) {
		if (subtotal > SystemConstants.CORPORATE_THRESHOLD_HIGH) {
			return subtotal * SystemConstants.CORPORATE_DISCOUNT_RATE_HIGH;
		}
		return subtotal * SystemConstants.CORPORATE_DISCOUNT_RATE;
	}

	@Override
	public void convertPoint(Customer c, double subtotal) {
		double earnedPoints = Math.floor(subtotal / SystemConstants.TOTAL_CONVERSION_POINTS * SystemConstants.CORPORATE_CONVERSION_RATE);
		c.setLoyaltyPoints(c.getLoyaltyPoints() + (int) earnedPoints);
	}
}
