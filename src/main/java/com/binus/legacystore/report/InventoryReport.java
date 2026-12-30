package com.binus.legacystore.report;

import com.binus.legacystore.model.*;

import java.util.List;

public class InventoryReport extends BaseReportTemplate {

	private final List<Product> products;

	public InventoryReport(List<Product> products) {
		this.products = products;
	}

	@Override
	protected String getTitle() {
		return "            INVENTORY REPORT                        ";
	}

	@Override
	protected String buildBody() {
		StringBuilder sb = new StringBuilder();
		int totalProducts = products.size();
		int outOfStockCount = 0;
		int lowStockCount = 0;
		double totalInventoryValue = 0;

		for (Product p : products) {
			if (p.getStockQuantity() == 0) {
				outOfStockCount++;
			} else if (p.getStockQuantity() < 10) {
				lowStockCount++;
			}
			totalInventoryValue += p.getPrice() * p.getStockQuantity();
		}

		sb.append("Total Products: ").append(totalProducts).append("\n");
		sb.append("Out of Stock: ").append(outOfStockCount).append("\n");
		sb.append("Low Stock (<10): ").append(lowStockCount).append("\n");
		sb.append("Total Inventory Value: Rp ").append(totalInventoryValue).append("\n\n");

		sb.append("Product List:\n");
		sb.append(SUB_DIVIDER);
		for (Product p : products) {
			sb.append(p.getProductId()).append(" - ").append(p.getName());
			sb.append(" (").append(p.getCategoryLabel()).append(")");
			sb.append(" - Stock: ").append(p.getStockQuantity());
			sb.append(" - Price: Rp ").append(p.getPrice());
			sb.append("\n");
		}
		return sb.toString();
	}
}
