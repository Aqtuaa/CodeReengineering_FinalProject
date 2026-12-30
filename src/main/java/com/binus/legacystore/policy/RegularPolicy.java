package com.binus.legacystore.policy;

import com.binus.legacystore.model.Customer;
import com.binus.legacystore.service.*;

public class RegularPolicy implements CustomerTierPolicy {

	@Override
	public double calculateDiscount(double subtotal) {
		return subtotal * SystemConstants.REGULAR_DISCOUNT_RATE;
	}
	
	@Override
	public void convertPoint(Customer c, double subtotal) {
		double earnedPoints = Math.floor(subtotal / SystemConstants.TOTAL_CONVERSION_POINTS * SystemConstants.REGULAR_CONVERSION_RATE);
		c.setLoyaltyPoints(c.getLoyaltyPoints() + (int) earnedPoints);
	}
}
