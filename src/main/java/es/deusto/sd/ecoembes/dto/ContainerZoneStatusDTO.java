package es.deusto.sd.ecoembes.dto;

import java.util.List;

public class ContainerZoneStatusDTO {

	private String postalCode;
	private int containerCount;
	private double averageFillLevel;
	private List<ContainerDTO> containers;

	public ContainerZoneStatusDTO() { }

	public ContainerZoneStatusDTO(String postalCode, int containerCount, double averageFillLevel, List<ContainerDTO> containers) {
		this.postalCode = postalCode;
		this.containerCount = containerCount;
		this.averageFillLevel = averageFillLevel;
		this.containers = containers;
	}

	public String getPostalCode() {
		return postalCode;
	}

	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}

	public int getContainerCount() {
		return containerCount;
	}

	public void setContainerCount(int containerCount) {
		this.containerCount = containerCount;
	}

	public double getAverageFillLevel() {
		return averageFillLevel;
	}

	public void setAverageFillLevel(double averageFillLevel) {
		this.averageFillLevel = averageFillLevel;
	}

	public List<ContainerDTO> getContainers() {
		return containers;
	}

	public void setContainers(List<ContainerDTO> containers) {
		this.containers = containers;
	}
}
