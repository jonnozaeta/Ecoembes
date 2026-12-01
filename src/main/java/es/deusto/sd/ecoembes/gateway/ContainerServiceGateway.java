package es.deusto.sd.ecoembes.gateway;

import es.deusto.sd.ecoembes.dto.ContainerStatusDTO;
import es.deusto.sd.ecoembes.dto.SensorUpdateDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ContainerServiceGateway {

    ContainerStatusDTO sendSensorUpdate(SensorUpdateDTO dto);

    List<ContainerStatusDTO> getUsageHistory(String containerId, LocalDate startDate, LocalDate endDate);

    Optional<ContainerStatusDTO> getLastLevel(String containerId);
}
