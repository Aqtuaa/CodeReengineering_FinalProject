package com.binus.legacystore.payment;

import com.binus.legacystore.model.*;

public class CashPayment implements PaymentStrategy{

	@Override
	public boolean pay(Customer customer, double amount) {
		return true;
	}

}
