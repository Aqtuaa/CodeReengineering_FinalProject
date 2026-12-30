package com.binus.legacystore.policy;

public interface CustomerTierPolicy {
	double calculateDiscount(double subtotal);
	double getPointsRate();
}
