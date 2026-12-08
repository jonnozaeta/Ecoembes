package es.deusto.sd.ecoembes.gateway;

import java.time.LocalDate;
import java.util.List;

import es.deusto.sd.ecoembes.dto.ContainerStatusDTO;
import es.deusto.sd.ecoembes.dto.SensorUpdateDTO;

public interface ContainerServiceGateway {

	ContainerStatusDTO sendSensorUpdate(SensorUpdateDTO dto);

	List<ContainerStatusDTO> getUsageHistory(String containerId, LocalDate startDate, LocalDate endDate);

	ContainerStatusDTO getLastLevel(String containerId);
}
