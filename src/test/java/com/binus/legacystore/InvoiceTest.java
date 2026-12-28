package com.binus.legacystore;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceTest {

    private final Invoice invoice = new Invoice();

    @Test
    void generateInvoice_andReceipt_containKeyDetails() {
        Customer vip = new Customer(3, "Carol", "carol@mail.com", 3);
        vip.address = new Address("Jl. Anggrek 1", "Jakarta", "11480", "Indonesia");

        Order order = new Order();
        order.orderId = 1001;
        order.subtotal = 100_000;
        order.discount = 10_000;
        order.shipping = 15_000;
        order.tax = 9_900;
        order.total = 114_900;
        order.paymentType = "CASH";
        order.shippingMethod = "REGULAR";
        order.status = "PAID";
        order.isGift = true;
        order.giftMessage = "Enjoy!";

        OrderItem item = new OrderItem(1, "Mouse", 1, 100_000);
        order.items.add(item);

        String inv = invoice.generateInvoice(order, vip);
        assertTrue(inv.contains("Invoice #: INV-1001"));
        assertTrue(inv.contains(">>> VIP CUSTOMER <<<"));
        assertTrue(inv.contains("Mouse"));
        assertTrue(inv.contains("Discount:"));
        assertTrue(inv.contains("TOTAL (IDR):"));
        assertTrue(inv.contains("*** GIFT ORDER ***"));
        assertTrue(inv.contains("Enjoy!"));

        String rcp = invoice.generateReceipt(order, vip);
        assertTrue(rcp.contains("Receipt #: RCP-1001"));
        assertTrue(rcp.contains("Mouse x1 = Rp 100000.0"));
        assertTrue(rcp.contains("TOTAL: Rp 114900.0"));
    }
}