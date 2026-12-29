package com.binus.legacystore;

public class EWalletPayment implements PaymentStrategy {

	private final Logger logger = new Logger("[PAY]");

	@Override
	public boolean pay(Customer customer, double amount) {
		if (amount > SystemConstants.E_WALLET_LIMIT) {
			logger.log("Amount exceeds e-wallet limit");
			return false;
		}
		return true;
	}
}
