package com.binus.legacystore;

import com.binus.legacystore.model.*;
import com.binus.legacystore.payment.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentProcessorTest {

	private final PaymentProcessor processor = new PaymentProcessor();
	private final Customer customer = new Customer(1, "Alice", "alice@mail.com", CustomerType.REGULAR);

	@Test
	void processPayment_validTypes_followLegacyLimits() {
		assertTrue(processor.processPayment(PaymentType.CASH, customer, 50_000));
		assertTrue(processor.processPayment(PaymentType.BANK_TRANSFER, customer, 50_000));

		assertTrue(processor.processPayment(PaymentType.CREDIT_CARD, customer, 100_000_000));
		assertFalse(processor.processPayment(PaymentType.CREDIT_CARD, customer, 100_000_001));

		assertTrue(processor.processPayment(PaymentType.E_WALLET, customer, 20_000_000));
		assertFalse(processor.processPayment(PaymentType.E_WALLET, customer, 20_000_001));
	}

	@Test
	void processPayment_unknownType_returnsFalse() {
		assertFalse(processor.processPayment(null, customer, 50_000));
	}
}
