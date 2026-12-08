package es.deusto.sd.ecoembes.dto;

import java.time.LocalDateTime;

public class AllocationResultDTO {

	private String allocationId;
	private String plantId;
	private String containerId;
	private double allocatedAmount;
	private String status;
	private LocalDateTime timestamp;

	public AllocationResultDTO() { }

	public AllocationResultDTO(String allocationId, String plantId, String containerId, double allocatedAmount, String status, LocalDateTime timestamp) {
		this.allocationId = allocationId;
		this.plantId = plantId;
		this.containerId = containerId;
		this.allocatedAmount = allocatedAmount;
		this.status = status;
		this.timestamp = timestamp;
	}

	public String getAllocationId() {
		return allocationId;
	}

	public void setAllocationId(String allocationId) {
		this.allocationId = allocationId;
	}

	public String getPlantId() {
		return plantId;
	}

	public void setPlantId(String plantId) {
		this.plantId = plantId;
	}

	public String getContainerId() {
		return containerId;
	}

	public void setContainerId(String containerId) {
		this.containerId = containerId;
	}

	public double getAllocatedAmount() {
		return allocatedAmount;
	}

	public void setAllocatedAmount(double allocatedAmount) {
		this.allocatedAmount = allocatedAmount;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(LocalDateTime timestamp) {
		this.timestamp = timestamp;
	}
}
