package es.deusto.sd.ecoembes.dto;

import java.time.LocalDate;

public class PlantCapacityDTO {

	private String plantId;
	private String name;
	private double totalCapacity;
	private double usedCapacity;
	private double availableCapacity;
	private LocalDate date;

	public PlantCapacityDTO() { }

	public PlantCapacityDTO(String plantId, String name, double totalCapacity, double usedCapacity, double availableCapacity, LocalDate date) {
		this.plantId = plantId;
		this.name = name;
		this.totalCapacity = totalCapacity;
		this.usedCapacity = usedCapacity;
		this.availableCapacity = availableCapacity;
		this.date = date;
	}

	public String getPlantId() {
		return plantId;
	}

	public void setPlantId(String plantId) {
		this.plantId = plantId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public double getTotalCapacity() {
		return totalCapacity;
	}

	public void setTotalCapacity(double totalCapacity) {
		this.totalCapacity = totalCapacity;
	}

	public double getUsedCapacity() {
		return usedCapacity;
	}

	public void setUsedCapacity(double usedCapacity) {
		this.usedCapacity = usedCapacity;
	}

	public double getAvailableCapacity() {
		return availableCapacity;
	}

	public void setAvailableCapacity(double availableCapacity) {
		this.availableCapacity = availableCapacity;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}
}
