package es.deusto.sd.ecoembes.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import es.deusto.sd.ecoembes.dao.ContainerDAO;
import es.deusto.sd.ecoembes.dto.ContainerDTO;
import es.deusto.sd.ecoembes.dto.ContainerStatusDTO;
import es.deusto.sd.ecoembes.dto.ContainerZoneStatusDTO;
import es.deusto.sd.ecoembes.dto.CreateContainerDTO;
import es.deusto.sd.ecoembes.dto.SensorUpdateDTO;
import es.deusto.sd.ecoembes.entity.Container;
import es.deusto.sd.ecoembes.entity.ContainerType;
import es.deusto.sd.ecoembes.gateway.ContainerServiceGateway;
import es.deusto.sd.ecoembes.gateway.ServiceGatewayFactory;

@Service
public class ContainerService {

	private final ContainerDAO containerDAO;
	private final ContainerServiceGateway containerGateway;

	public ContainerService(ContainerDAO containerDAO, ServiceGatewayFactory gatewayFactory) {
		this.containerDAO = containerDAO;
		this.containerGateway = gatewayFactory.createContainerGateway();

		if (containerDAO.count() == 0) {
			containerDAO.save(new Container("CONT-48001-01", "48001", ContainerType.YELLOW_PLASTIC, 3000.0, 45.0, LocalDateTime.now().minusHours(2)));
			containerDAO.save(new Container("CONT-48001-02", "48001", ContainerType.GREEN_GLASS, 2500.0, 70.0, LocalDateTime.now().minusHours(1)));
			containerDAO.save(new Container("CONT-48002-01", "48002", ContainerType.BLUE_PAPER, 3000.0, 30.0, LocalDateTime.now().minusHours(3)));
		}
	}

	public boolean containerExists(String containerId) {
		return containerDAO.existsById(containerId);
	}

	public ContainerDTO createContainer(CreateContainerDTO dto) {
		Container container = new Container(dto.getContainerId(), dto.getPostalCode(), dto.getType(), dto.getCapacity(), 0.0, LocalDateTime.now());
		containerDAO.save(container);

		return toDTO(container);
	}

	public ContainerStatusDTO sensorUpdate(SensorUpdateDTO dto) {
		if (dto.getTimestamp() == null) {
			dto.setTimestamp(LocalDateTime.now());
		}

		ContainerStatusDTO status = containerGateway.sendSensorUpdate(dto);

		Container container = containerDAO.findById(dto.getContainerId()).get();
		container.setCurrentLevel(dto.getCurrentLevel());
		container.setLastUpdated(dto.getTimestamp());
		containerDAO.save(container);

		return status;
	}

	public List<ContainerStatusDTO> getContainerUsage(String containerId, LocalDate startDate, LocalDate endDate) {
		return containerGateway.getUsageHistory(containerId, startDate, endDate);
	}

	public List<ContainerZoneStatusDTO> getZoneStatus(String postalCode) {
		List<ContainerZoneStatusDTO> result = new ArrayList<>();
		List<Container> containers = containerDAO.findByPostalCode(postalCode);

		if (containers.isEmpty()) {
			return result;
		}

		List<ContainerDTO> containerDTOs = new ArrayList<>();
		double total = 0;

		for (Container container : containers) {
			containerDTOs.add(toDTO(container));
			total = total + container.getCurrentLevel();
		}

		result.add(new ContainerZoneStatusDTO(postalCode, containers.size(), total / containers.size(), containerDTOs));

		return result;
	}

	private ContainerDTO toDTO(Container container) {
		return new ContainerDTO(container.getId(), container.getPostalCode(), container.getType(), container.getCapacity(),
				container.getCurrentLevel(), container.getLastUpdated());
	}
}
