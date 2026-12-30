package com.binus.legacystore.payment;

import com.binus.legacystore.model.*;

public class BankTransferPayment implements PaymentStrategy {

	@Override
	public boolean pay(Customer customer, double amount) {
		return true;
	}
}
