package com.binus.legacystore.report;

import com.binus.legacystore.model.*;

import java.util.List;

public class SalesReport extends BaseReportTemplate {

	private final List<Order> orders;

	public SalesReport(List<Order> orders) {
		this.orders = orders;
	}

	@Override
	protected String getTitle() {
		return "              SALES REPORT                          ";
	}

	@Override
	protected String buildBody() {
		StringBuilder sb = new StringBuilder();
		double totalSales = 0;
		double totalDiscount = 0;
		double totalTax = 0;
		double totalShipping = 0;
		int orderCount = 0;

		for (Order o : orders) {
			if (o.getStatus() != OrderStatus.CANCELLED) {
				totalSales += o.getTotal();
				totalDiscount += o.getDiscount();
				totalTax += o.getTax();
				totalShipping += o.getShipping();
				orderCount++;
			}
		}

		sb.append("Total Orders: ").append(orderCount).append("\n");
		sb.append("Total Sales: Rp ").append(totalSales).append("\n");
		sb.append("Total Discount: Rp ").append(totalDiscount).append("\n");
		sb.append("Total Tax: Rp ").append(totalTax).append("\n");
		sb.append("Total Shipping: Rp ").append(totalShipping).append("\n");
		sb.append("Average Order Value: Rp ");
		if (orderCount > 0) {
			sb.append(totalSales / orderCount);
		} else {
			sb.append("0");
		}
		sb.append("\n\n");

		sb.append("Order Details:\n");
		sb.append(SUB_DIVIDER);
		for (Order o : orders) {
			sb.append("Order #").append(o.getOrderId());
			sb.append(" - ").append(o.getStatus());
			sb.append(" - Rp ").append(o.getTotal());
			sb.append("\n");
		}
		return sb.toString();
	}
}
