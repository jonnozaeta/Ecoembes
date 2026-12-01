package es.deusto.sd.ecoembes.service;

import es.deusto.sd.ecoembes.dao.AllocationDAO;
import es.deusto.sd.ecoembes.dto.AllocationDTO;
import es.deusto.sd.ecoembes.dto.AllocationResultDTO;
import es.deusto.sd.ecoembes.dto.PlantCapacityDTO;
import es.deusto.sd.ecoembes.entity.Allocation;
import es.deusto.sd.ecoembes.gateway.PlantServiceGateway;
import es.deusto.sd.ecoembes.gateway.ServiceGatewayFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PlantService {

    public enum AllocationStatus {
        SUCCESS,
        CONTAINER_NOT_FOUND
    }

    public static class AllocationResponse {
        private final AllocationStatus status;
        private final AllocationResultDTO result;

        public AllocationResponse(AllocationStatus status, AllocationResultDTO result) {
            this.status = status;
            this.result = result;
        }

        public AllocationStatus getStatus() {
            return status;
        }

        public AllocationResultDTO getResult() {
            return result;
        }
    }

    private final AllocationDAO allocationDAO;
    private final ContainerService containerService;
    private final PlantServiceGateway plantGateway;

    public PlantService(AllocationDAO allocationDAO,
                        ContainerService containerService,
                        ServiceGatewayFactory gatewayFactory) {
        this.allocationDAO = allocationDAO;
        this.containerService = containerService;
        this.plantGateway = gatewayFactory.createPlantGateway();
    }

    public List<PlantCapacityDTO> getPlantsCapacity(LocalDate date) {
        return plantGateway.getPlantsCapacity(date != null ? date : LocalDate.now());
    }

    public AllocationResponse allocateWaste(String plantId, AllocationDTO dto) {
        if (dto.getContainerId() != null && !dto.getContainerId().isBlank()
                && !containerService.exists(dto.getContainerId())) {
            return new AllocationResponse(AllocationStatus.CONTAINER_NOT_FOUND, null);
        }

        AllocationResultDTO result = plantGateway.allocate(plantId, dto);

        LocalDate allocationDate = dto.getAllocationDate() != null ? dto.getAllocationDate() : LocalDate.now();
        Allocation allocation = new Allocation(
                result.getAllocationId(),
                plantId,
                dto.getContainerId(),
                dto.getWasteAmount(),
                dto.getWasteType(),
                allocationDate.atStartOfDay(),
                result.getStatus());
        allocationDAO.save(allocation);

        return new AllocationResponse(AllocationStatus.SUCCESS, result);
    }
}
