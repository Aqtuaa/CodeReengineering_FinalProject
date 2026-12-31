package com.binus.legacystore;

import com.binus.legacystore.model.*;
import com.binus.legacystore.report.*;
import com.binus.legacystore.service.*;

import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        OrderManager manager = new OrderManager();

        Customer alice = new Customer(1, "Alice Wijaya", "alice@example.com", CustomerType.MEMBER);
        alice.setPhoneNumber("0812-3456-7890");
        alice.setAddress(new Address("Jl. Sudirman No. 1", "Jakarta", "10220", "Indonesia"));
        manager.addCustomer(alice);

        Customer bob = new Customer(2, "Bob Santoso", "bob@example.com", CustomerType.VIP);
        bob.setPhoneNumber("0813-1111-2222");
        bob.setAddress(new Address("Jl. Thamrin No. 5", "Jakarta", "10310", "Indonesia"));
        manager.addCustomer(bob);

        Customer corp = new Customer(3, "PT Maju Jaya", "purchasing@majujaya.co.id", CustomerType.CORPORATE);
        corp.setPhoneNumber("021-555-0000");
        corp.setAddress(new Address("Jl. HR Rasuna Said Kav. 22", "Jakarta", "12950", "Indonesia"));
        corp.setTaxId("01.234.567.8-901.000");
        corp.setContactPerson("Pak Budi");
        manager.addCustomer(corp);

        Customer reguler = new Customer(4, "Citra Dewi", "citra@example.com", CustomerType.REGULAR);
        reguler.setPhoneNumber("0856-7777-8888");
        reguler.setAddress(new Address("Jl. Margonda Raya No. 100", "Depok", "16424", "Indonesia"));
        manager.addCustomer(reguler);

        manager.addProduct(new Product(101, "Laptop Gaming X1", 18500000, 1, 2.5, 10));
        manager.addProduct(new Product(102, "Wireless Mouse",     350000, 1, 0.2, 50));
        manager.addProduct(new Product(103, "Mechanical Keyboard", 1200000, 1, 1.1, 20));
        manager.addProduct(new Product(201, "Clean Code (Book)",  450000, 2, 0.6, 30));
        manager.addProduct(new Product(202, "Refactoring (Book)", 550000, 2, 0.7, 25));
        manager.addProduct(new Product(301, "T-Shirt Polos",      150000, 3, 0.3, 100));
        manager.addProduct(new Product(401, "Kopi Arabika 200g",   95000, 4, 0.2, 80));

        Map<Integer, Integer> aliceCart = new HashMap<>();
        aliceCart.put(101, 1);
        aliceCart.put(102, 2);
        Order aliceOrder = manager.createOrder(
            1, aliceCart, PaymentType.CREDIT_CARD, ShippingMethod.REGULAR , null, false, null, 0);

        Map<Integer, Integer> bobCart = new HashMap<>();
        bobCart.put(103, 2);
        bobCart.put(201, 1);
        Order bobOrder = manager.createOrder(
            2, bobCart, PaymentType.E_WALLET, ShippingMethod.EXPRESS, "DISKON10", false, null, 0);

        Map<Integer, Integer> corpCart = new HashMap<>();
        corpCart.put(201, 10);
        corpCart.put(202, 10);
        manager.createOrder(
            3, corpCart, PaymentType.BANK_TRANSFER, ShippingMethod.OVERNIGHT, null, false, null, 0);

        Map<Integer, Integer> citraCart = new HashMap<>();
        citraCart.put(301, 1);
        citraCart.put(401, 2);
        Order citraOrder = manager.createOrder(
            4, citraCart, PaymentType.CASH, ShippingMethod.PICKUP, null, true, "Happy birthday!", 0);

        Invoice invoice = new Invoice();
        if (aliceOrder != null) {
            System.out.println("\n--- INVOICE FOR ALICE ---");
            System.out.println(invoice.generateInvoice(aliceOrder, alice));
        }

        if (bobOrder != null) {
            manager.shipOrder(bobOrder.getOrderId(), "JNE12345678");
        }

        if (citraOrder != null) {
            manager.cancelOrder(citraOrder.getOrderId());
        }

        ReportGenerator rg = new ReportGenerator();
        System.out.println(rg.generateSalesReport(manager.getAllOrders(), manager.getAllCustomers()));
        System.out.println(rg.generateCustomerReport(manager.getAllCustomers(), manager.getAllOrders()));
        System.out.println(rg.generateInventoryReport(manager.getAllProducts()));
        System.out.println(rg.generateLoyaltyReport(manager.getAllCustomers()));
    }
}
