package com.binus.legacystore;

public class BankTransferPayment implements PaymentStrategy {

	@Override
	public boolean pay(Customer customer, double amount) {
		return true;
	}
}
