package com.binus.legacystore;

import com.binus.legacystore.model.*;
import com.binus.legacystore.report.*;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class ReportGeneratorTest {

    private final ReportGenerator generator = new ReportGenerator();

    @Test
    void generateReports_summarizeOrdersCustomersAndInventory() {
        Customer regular = new Customer(1, "Alice", "alice@mail.com", CustomerType.REGULAR);
        Customer vip = new Customer(3, "Carol", "carol@mail.com", CustomerType.VIP);
        vip.setTotalSpent(200_000);

        Order paid = new Order();
        paid.setOrderId(1001);
        paid.setStatus(OrderStatus.PAID);
        paid.setTotal(200_000);
        paid.setDiscount(10_000);
        paid.setTax(20_000);
        paid.setShipping(15_000);

        Order cancelled = new Order();
        cancelled.setOrderId(1002);
        cancelled.setStatus(OrderStatus.CANCELLED);
        cancelled.setTotal(500_000);

        Product outOfStock = new Product(1, "SoldOut", 50_000, 1, 1.0, 0);
        Product lowStock = new Product(2, "Few", 100_000, 2, 1.0, 5);

        String sales = generator.generateSalesReport(Arrays.asList(paid, cancelled), Arrays.asList(regular, vip));
        assertTrue(sales.contains("SALES REPORT"));
        assertTrue(sales.contains("Total Orders: 1"));
        assertTrue(sales.contains("Total Sales: Rp 200000.0"));

        String customers = generator.generateCustomerReport(Arrays.asList(regular, vip), Collections.singletonList(paid));
        assertTrue(customers.contains("CUSTOMER REPORT"));
        assertTrue(customers.contains("Total Customers: 2"));
        assertTrue(customers.contains("Active Customers: 2"));
        assertTrue(customers.contains("VIP: 1"));

        String inventory = generator.generateInventoryReport(Arrays.asList(outOfStock, lowStock));
        assertTrue(inventory.contains("INVENTORY REPORT"));
        assertTrue(inventory.contains("Out of Stock: 1"));
        assertTrue(inventory.contains("Low Stock (<10): 1"));
        assertTrue(inventory.contains("Total Inventory Value: Rp 500000.0"));
    }

    @Test
    void generateLoyaltyReport_listsActiveCustomersWithLifetimePoints() {
        Customer active = new Customer(1, "Alice", "alice@mail.com", CustomerType.MEMBER);
        active.setLoyaltyPoints(520);
        active.setTotalPointsEarned(20);
        active.setTotalPointsRedeemed(1_000);

        Customer inactive = new Customer(2, "Eve", "eve@mail.com", CustomerType.REGULAR);
        inactive.setActive(false);
        inactive.setLoyaltyPoints(300);

        String report = generator.generateLoyaltyReport(Arrays.asList(active, inactive));
        assertTrue(report.contains("LOYALTY REPORT"));
        assertTrue(report.contains("Alice"));
        assertTrue(report.contains("Balance: 520"));
        assertTrue(report.contains("Earned: 20"));
        assertTrue(report.contains("Redeemed: 1000"));
        assertFalse(report.contains("Eve"));
    }
}