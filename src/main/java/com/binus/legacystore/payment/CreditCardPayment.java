package com.binus.legacystore.payment;

import com.binus.legacystore.model.*;
import com.binus.legacystore.service.*;

public class CreditCardPayment implements PaymentStrategy {

	private final Logger logger = new Logger("[PAY]");

	@Override
	public boolean pay(Customer customer, double amount) {
		if (amount > SystemConstants.CREDIT_CARD_LIMIT) {
			logger.log("Amount exceeds credit card limit");
			return false;
		}
		return true;
	}
}
