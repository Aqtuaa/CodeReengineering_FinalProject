package com.binus.legacystore.model;

public class Address {
	private final String street;
	private final String city;
	private final String postalCode;
	private final String country;

	public Address(String street, String city, String postalCode, String country) {
		super();
		this.street = street;
		this.city = city;
		this.postalCode = postalCode;
		this.country = country;
	}

	public String getStreet() {
		return street;
	}

	public String getCity() {
		return city;
	}

	public String getPostalCode() {
		return postalCode;
	}

	public String getCountry() {
		return country;
	}

	public String format(String indent) {
		return indent + street + "\n" + indent + city + ", " + postalCode + "\n" + indent + country + "\n";
	}

}
