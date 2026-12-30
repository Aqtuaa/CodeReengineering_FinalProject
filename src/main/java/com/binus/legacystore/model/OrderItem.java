package com.binus.legacystore.model;

public class OrderItem {

    private int productId;
    private String productName;
    private int quantity;
    private double unitPrice;
    private double subtotal;

    private double itemDiscount;
    private String notes;


    public OrderItem(int productId, String productName, int quantity, double unitPrice) {
        this.setProductId(productId);
        this.setProductName(productName);
        this.setQuantity(quantity);
        this.setUnitPrice(unitPrice);
        this.setSubtotal(quantity * unitPrice);
    }


	public String getNotes() {
		return notes;
	}


	public void setNotes(String notes) {
		this.notes = notes;
	}


	public double getItemDiscount() {
		return itemDiscount;
	}


	public void setItemDiscount(double itemDiscount) {
		this.itemDiscount = itemDiscount;
	}


	public double getSubtotal() {
		return subtotal;
	}


	public void setSubtotal(double subtotal) {
		this.subtotal = subtotal;
	}


	public double getUnitPrice() {
		return unitPrice;
	}


	public void setUnitPrice(double unitPrice) {
		this.unitPrice = unitPrice;
	}


	public int getQuantity() {
		return quantity;
	}


	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}


	public String getProductName() {
		return productName;
	}


	public void setProductName(String productName) {
		this.productName = productName;
	}


	public int getProductId() {
		return productId;
	}


	public void setProductId(int productId) {
		this.productId = productId;
	}
}
