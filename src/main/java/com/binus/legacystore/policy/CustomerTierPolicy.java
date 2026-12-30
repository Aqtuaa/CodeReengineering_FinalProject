package com.binus.legacystore.policy;

import com.binus.legacystore.model.Customer;

public interface CustomerTierPolicy {
	double calculateDiscount(double subtotal);
	void convertPoint(Customer c, double subtotal);
}
