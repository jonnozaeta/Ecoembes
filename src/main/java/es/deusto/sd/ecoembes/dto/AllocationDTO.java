package es.deusto.sd.ecoembes.dto;

import es.deusto.sd.ecoembes.entity.ContainerType;
import java.time.LocalDate;

public class AllocationDTO {

	private String containerId;
	private double wasteAmount;
	private ContainerType wasteType;
	private LocalDate allocationDate;

	public AllocationDTO() { }

	public AllocationDTO(String containerId, double wasteAmount, ContainerType wasteType, LocalDate allocationDate) {
		this.containerId = containerId;
		this.wasteAmount = wasteAmount;
		this.wasteType = wasteType;
		this.allocationDate = allocationDate;
	}

	public String getContainerId() {
		return containerId;
	}

	public void setContainerId(String containerId) {
		this.containerId = containerId;
	}

	public double getWasteAmount() {
		return wasteAmount;
	}

	public void setWasteAmount(double wasteAmount) {
		this.wasteAmount = wasteAmount;
	}

	public ContainerType getWasteType() {
		return wasteType;
	}

	public void setWasteType(ContainerType wasteType) {
		this.wasteType = wasteType;
	}

	public LocalDate getAllocationDate() {
		return allocationDate;
	}

	public void setAllocationDate(LocalDate allocationDate) {
		this.allocationDate = allocationDate;
	}
}
