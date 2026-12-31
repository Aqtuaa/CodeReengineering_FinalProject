package com.binus.legacystore;

import com.binus.legacystore.model.*;
import com.binus.legacystore.report.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceTest {

    private final Invoice invoice = new Invoice();

    @Test
    void generateInvoice_andReceipt_containKeyDetails() {
        Customer vip = new Customer(3, "Carol", "carol@mail.com", CustomerType.VIP);
        vip.setAddress(new Address("Jl. Anggrek 1", "Jakarta", "11480", "Indonesia"));

        Order order = new Order();
        order.setOrderId(1001);
        order.setSubtotal(100_000);
        order.setDiscount(10_000);
        order.setShipping(15_000);
        order.setTax(9_900);
        order.setTotal(114_900);
        order.setPaymentType(PaymentType.CASH);
        order.setShippingMethod(ShippingMethod.REGULAR);
        order.setStatus(OrderStatus.PAID);
        order.setGift(true);
        order.setGiftMessage("Enjoy!");

        OrderItem item = new OrderItem(1, "Mouse", 1, 100_000);
        order.getItems().add(item);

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

    @Test
    void generateInvoice_displaysPointsEarnedAndRedeemed() {
        Customer member = new Customer(2, "Bob", "bob@mail.com", CustomerType.MEMBER);
        member.setAddress(new Address("Jl. Thamrin 1", "Jakarta", "10310", "Indonesia"));

        Order order = new Order();
        order.setOrderId(1002);
        order.setSubtotal(200_000);
        order.setDiscount(100_000);
        order.setShipping(0);
        order.setTax(11_000);
        order.setTotal(111_000);
        order.setPaymentType(PaymentType.CASH);
        order.setShippingMethod(ShippingMethod.PICKUP);
        order.setStatus(OrderStatus.PAID);
        order.setPointsEarned(30);
        order.setPointsRedeemed(1_000);
        order.addItem(new OrderItem(1, "Mouse", 2, 100_000));

        String inv = invoice.generateInvoice(order, member);
        assertTrue(inv.contains("Points Earned: 30"));
        assertTrue(inv.contains("Points Redeemed: 1000"));
    }
}