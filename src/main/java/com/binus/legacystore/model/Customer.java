package com.binus.legacystore.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Customer {

	private int id;
	private String name;
	private String email;
	private String phoneNumber;
	private int loyaltyPoints = 0;
	private int totalPointsEarned = 0;
	private int totalPointsRedeemed = 0;

	private Address address;

	private CustomerType customerType;

	private double totalSpent;
	private int yearJoined;
	private boolean isActive;

	private String notes;
	private String referralSource;

	private String taxId;
	private String contactPerson;

	private List<Integer> orderHistory = new ArrayList<>();

	public Customer(int id, String name, String email, CustomerType customerType) {
		this.setId(id);
		this.setName(name);
		this.setEmail(email);
		this.setCustomerType(customerType);
		this.setActive(true);
		this.setYearJoined(2024);
	}

	public String getCustomerTypeLabel() {
		if (getCustomerType() == CustomerType.REGULAR) {
			return "REGULAR";
		}
		if (getCustomerType() == CustomerType.MEMBER) {
			return "MEMBER";
		}
		if (getCustomerType() == CustomerType.VIP) {
			return "VIP";
		}
		if (getCustomerType() == CustomerType.CORPORATE) {
			return "CORPORATE";
		}
		return "UNKNOWN";
	}

	public String getContactPerson() {
		return contactPerson;
	}

	public void setContactPerson(String contactPerson) {
		this.contactPerson = contactPerson;
	}

	public String getTaxId() {
		return taxId;
	}

	public void setTaxId(String taxId) {
		this.taxId = taxId;
	}

	public String getReferralSource() {
		return referralSource;
	}

	public void setReferralSource(String referralSource) {
		this.referralSource = referralSource;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean isActive) {
		this.isActive = isActive;
	}

	public int getYearJoined() {
		return yearJoined;
	}

	public void setYearJoined(int yearJoined) {
		this.yearJoined = yearJoined;
	}

	public double getTotalSpent() {
		return totalSpent;
	}

	public void setTotalSpent(double totalSpent) {
		this.totalSpent = totalSpent;
	}

	public CustomerType getCustomerType() {
		return customerType;
	}

	public void setCustomerType(CustomerType customerType) {
		this.customerType = customerType;
	}

	public Address getAddress() {
		return address;
	}

	public void setAddress(Address address) {
		this.address = address;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public List<Integer> getOrderHistory() {
		return Collections.unmodifiableList(orderHistory);
	}

	public void addOrderHistory(int orderId) {
		orderHistory.add(orderId);
	}

	public int getLoyaltyPoints() {
		return loyaltyPoints;
	}

	public void setLoyaltyPoints(int loyaltyPoints) {
		this.loyaltyPoints = loyaltyPoints;
	}

	public int getTotalPointsEarned() {
		return totalPointsEarned;
	}

	public void setTotalPointsEarned(int totalPointsEarned) {
		this.totalPointsEarned = totalPointsEarned;
	}

	public int getTotalPointsRedeemed() {
		return totalPointsRedeemed;
	}

	public void setTotalPointsRedeemed(int totalPointsRedeemed) {
		this.totalPointsRedeemed = totalPointsRedeemed;
	}

}
