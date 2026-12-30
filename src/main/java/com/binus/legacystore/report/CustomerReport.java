package com.binus.legacystore.report;

import com.binus.legacystore.model.*;

import java.util.List;

public class CustomerReport extends BaseReportTemplate {

	private final List<Customer> customers;

	public CustomerReport(List<Customer> customers) {
		this.customers = customers;
	}

	@Override
	protected String getTitle() {
		return "            CUSTOMER REPORT                         ";
	}

	@Override
	protected String buildBody() {
		StringBuilder sb = new StringBuilder();
		int totalCustomers = customers.size();
		int activeCustomers = 0;
		int regularCount = 0;
		int memberCount = 0;
		int vipCount = 0;
		int corporateCount = 0;

		for (Customer c : customers) {
			if (c.isActive()) {
				activeCustomers++;
			}
			if (c.getCustomerType() == CustomerType.REGULAR) {
				regularCount++;
			} else if (c.getCustomerType() == CustomerType.MEMBER) {
				memberCount++;
			} else if (c.getCustomerType() == CustomerType.VIP) {
				vipCount++;
			} else if (c.getCustomerType() == CustomerType.CORPORATE) {
				corporateCount++;
			}
		}

		sb.append("Total Customers: ").append(totalCustomers).append("\n");
		sb.append("Active Customers: ").append(activeCustomers).append("\n");
		sb.append("  Regular: ").append(regularCount).append("\n");
		sb.append("  Member: ").append(memberCount).append("\n");
		sb.append("  VIP: ").append(vipCount).append("\n");
		sb.append("  Corporate: ").append(corporateCount).append("\n\n");

		sb.append("Customer List:\n");
		sb.append(SUB_DIVIDER);
		for (Customer c : customers) {
			sb.append(c.getId()).append(" - ").append(c.getName());
			sb.append(" (").append(c.getCustomerTypeLabel()).append(")");
			sb.append(" - Spent: Rp ").append(c.getTotalSpent());
			sb.append("\n");
		}
		return sb.toString();
	}
}
