package es.deusto.sd.ecoembes.dto;

import java.time.LocalDateTime;

public class SensorUpdateDTO {

	private String containerId;
	private Double currentLevel;
	private LocalDateTime timestamp;

	public SensorUpdateDTO() { }

	public SensorUpdateDTO(String containerId, Double currentLevel, LocalDateTime timestamp) {
		this.containerId = containerId;
		this.currentLevel = currentLevel;
		this.timestamp = timestamp;
	}

	public String getContainerId() {
		return containerId;
	}

	public void setContainerId(String containerId) {
		this.containerId = containerId;
	}

	public Double getCurrentLevel() {
		return currentLevel;
	}

	public void setCurrentLevel(Double currentLevel) {
		this.currentLevel = currentLevel;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(LocalDateTime timestamp) {
		this.timestamp = timestamp;
	}
}
