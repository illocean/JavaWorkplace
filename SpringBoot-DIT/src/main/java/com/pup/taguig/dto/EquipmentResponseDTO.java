package com.pup.taguig.dto;

public class EquipmentResponseDTO {

	private Long id;
	private String name;
	private String category;
	private String brand;
	private int quantity;
	private String status;
	private String location;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getBrand() {
		return brand;
	}

	public void setBrand(String brand) {
		this.brand = brand;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public EquipmentResponseDTO(Long id, String name, String category, String brand, int quantity, String status,
			String location) {
		super();
		this.id = id;
		this.name = name;
		this.category = category;
		this.brand = brand;
		this.quantity = quantity;
		this.status = status;
		this.location = location;
	}

	public EquipmentResponseDTO() {
	}

}
