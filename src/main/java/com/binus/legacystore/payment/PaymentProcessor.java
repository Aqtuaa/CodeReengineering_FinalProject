package com.binus.legacystore.payment;

import com.binus.legacystore.model.*;
import com.binus.legacystore.service.*;

public class PaymentProcessor {

	private final Logger logger = new Logger("[PAY]");

	public boolean processPayment(PaymentType paymentType, Customer customer, double amount) {
		PaymentStrategy strategy = PaymentStrategyFactory.create(paymentType);
		if (strategy == null) {
			logger.log("Unknown payment type: " + paymentType);
			return false;
		}
		logger.log("Processing " + paymentType + " payment for " + customer.getName() + " of Rp " + amount);
		boolean success = strategy.pay(customer, amount);
		if (!success) {
			logger.log("Payment failed for " + paymentType);
		}
		return success;
	}

	public boolean refundPayment(PaymentType paymentType, Customer customer, double amount) {
		logger.log("Refund requested for " + paymentType + " of Rp " + amount);
		return true;
	}

	public String lastTransactionId;

	public String getLastTransactionId() {
		return lastTransactionId;
	}
}
