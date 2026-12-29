package com.binus.legacystore;

public class CashPayment implements PaymentStrategy{

	@Override
	public boolean pay(Customer customer, double amount) {
		return true;
	}

}
