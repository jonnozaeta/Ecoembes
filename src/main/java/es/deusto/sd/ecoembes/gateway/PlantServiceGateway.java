package es.deusto.sd.ecoembes.gateway;

import es.deusto.sd.ecoembes.dto.AllocationDTO;
import es.deusto.sd.ecoembes.dto.AllocationResultDTO;
import es.deusto.sd.ecoembes.dto.PlantCapacityDTO;

import java.time.LocalDate;
import java.util.List;

public interface PlantServiceGateway {

    List<PlantCapacityDTO> getPlantsCapacity(LocalDate date);

    AllocationResultDTO allocate(String plantId, AllocationDTO dto);
}
