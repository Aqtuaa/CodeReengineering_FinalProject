package com.binus.legacystore.payment;

import com.binus.legacystore.model.*;

public interface PaymentStrategy {
	boolean pay(Customer customer, double amount);
}
