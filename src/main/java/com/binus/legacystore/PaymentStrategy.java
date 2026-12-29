package com.binus.legacystore;

public interface PaymentStrategy {
	boolean pay(Customer customer, double amount);
}
