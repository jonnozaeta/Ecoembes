package es.deusto.sd.ecoembes.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import es.deusto.sd.ecoembes.dao.AllocationDAO;
import es.deusto.sd.ecoembes.dto.AllocationDTO;
import es.deusto.sd.ecoembes.dto.AllocationResultDTO;
import es.deusto.sd.ecoembes.dto.PlantCapacityDTO;
import es.deusto.sd.ecoembes.entity.Allocation;
import es.deusto.sd.ecoembes.gateway.PlantServiceGateway;
import es.deusto.sd.ecoembes.gateway.ServiceGatewayFactory;

@Service
public class PlantService {

	private final AllocationDAO allocationDAO;
	private final PlantServiceGateway plantGateway;

	public PlantService(AllocationDAO allocationDAO, ServiceGatewayFactory gatewayFactory) {
		this.allocationDAO = allocationDAO;
		this.plantGateway = gatewayFactory.createPlantGateway();
	}

	public List<PlantCapacityDTO> getPlantsCapacity(LocalDate date) {
		return plantGateway.getPlantsCapacity(date);
	}

	public AllocationResultDTO allocate(String plantId, AllocationDTO dto) {
		if (dto.getAllocationDate() == null) {
			dto.setAllocationDate(LocalDate.now());
		}

		AllocationResultDTO result = plantGateway.allocate(plantId, dto);

		Allocation allocation = new Allocation(result.getAllocationId(), plantId, dto.getContainerId(), dto.getWasteAmount(),
				dto.getWasteType(), dto.getAllocationDate().atStartOfDay(), result.getStatus());
		allocationDAO.save(allocation);

		return result;
	}
}
