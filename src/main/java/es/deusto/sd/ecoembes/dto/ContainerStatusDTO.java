package es.deusto.sd.ecoembes.dto;

import java.time.LocalDateTime;

public class ContainerStatusDTO {

	private String containerId;
	private double level;
	private LocalDateTime timestamp;

	public ContainerStatusDTO() { }

	public ContainerStatusDTO(String containerId, double level, LocalDateTime timestamp) {
		this.containerId = containerId;
		this.level = level;
		this.timestamp = timestamp;
	}

	public String getContainerId() {
		return containerId;
	}

	public void setContainerId(String containerId) {
		this.containerId = containerId;
	}

	public double getLevel() {
		return level;
	}

	public void setLevel(double level) {
		this.level = level;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(LocalDateTime timestamp) {
		this.timestamp = timestamp;
	}
}
