package es.deusto.sd.ecoembes.dto;

import es.deusto.sd.ecoembes.entity.ContainerType;

public class CreateContainerDTO {

	private String containerId;
	private String postalCode;
	private ContainerType type;
	private double capacity;

	public CreateContainerDTO() { }

	public CreateContainerDTO(String containerId, String postalCode, ContainerType type, double capacity) {
		this.containerId = containerId;
		this.postalCode = postalCode;
		this.type = type;
		this.capacity = capacity;
	}

	public String getContainerId() {
		return containerId;
	}

	public void setContainerId(String containerId) {
		this.containerId = containerId;
	}

	public String getPostalCode() {
		return postalCode;
	}

	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}

	public ContainerType getType() {
		return type;
	}

	public void setType(ContainerType type) {
		this.type = type;
	}

	public double getCapacity() {
		return capacity;
	}

	public void setCapacity(double capacity) {
		this.capacity = capacity;
	}
}
