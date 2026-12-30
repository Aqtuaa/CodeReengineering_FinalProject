package com.binus.legacystore.payment;

import com.binus.legacystore.model.*;

public class PaymentStrategyFactory {

	public static PaymentStrategy create(PaymentType paymentType) {
		if (paymentType == null) {
			return null;
		}
		switch (paymentType) {
			case CASH:
				return new CashPayment();
			case CREDIT_CARD:
				return new CreditCardPayment();
			case BANK_TRANSFER:
				return new BankTransferPayment();
			case E_WALLET:
				return new EWalletPayment();
			default:
				return null;
		}
	}
}