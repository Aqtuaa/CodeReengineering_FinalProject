package com.binus.legacystore.report;

import com.binus.legacystore.model.Customer;

import java.util.List;

public class LoyaltyReport extends BaseReportTemplate {

	private final List<Customer> customers;

	public LoyaltyReport(List<Customer> customers) {
		this.customers = customers;
	}

	@Override
	protected String getTitle() {
		return "             LOYALTY REPORT                         ";
	}

	@Override
	protected String buildBody() {
		StringBuilder sb = new StringBuilder();
		sb.append("Active Customer Loyalty Summary:\n");
		sb.append(SUB_DIVIDER);
		for (Customer c : customers) {
			if (c.isActive()) {
				sb.append(c.getId()).append(" - ").append(c.getName());
				sb.append(" (").append(c.getCustomerTypeLabel()).append(")");
				sb.append(" - Balance: ").append(c.getLoyaltyPoints());
				sb.append(" - Earned: ").append(c.getTotalPointsEarned());
				sb.append(" - Redeemed: ").append(c.getTotalPointsRedeemed());
				sb.append("\n");
			}
		}
		return sb.toString();
	}
}
