package es.deusto.sd.ecoembes.service;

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
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ContainerService {

    private final ContainerDAO containerDAO;
    private final ContainerServiceGateway containerGateway;

    public ContainerService(ContainerDAO containerDAO, ServiceGatewayFactory gatewayFactory) {
        this.containerDAO = containerDAO;
        this.containerGateway = gatewayFactory.createContainerGateway();
    }

    @PostConstruct
    public void seedInitialData() {
        if (containerDAO.count() == 0) {
            Container c1 = new Container("CONT-48001-01", "48001", ContainerType.YELLOW_PLASTIC, 3000.0, 45.0, LocalDateTime.now().minusHours(2));
            Container c2 = new Container("CONT-48001-02", "48001", ContainerType.GREEN_GLASS, 2500.0, 70.0, LocalDateTime.now().minusHours(1));
            Container c3 = new Container("CONT-48002-01", "48002", ContainerType.BLUE_PAPER, 3000.0, 30.0, LocalDateTime.now().minusHours(3));
            containerDAO.saveAll(List.of(c1, c2, c3));
        }
    }

    public boolean exists(String containerId) {
        return containerDAO.existsById(containerId);
    }

    public Optional<ContainerDTO> createContainer(CreateContainerDTO dto) {
        if (containerDAO.existsById(dto.getContainerId())) {
            return Optional.empty();
        }
        Container container = new Container(
                dto.getContainerId(),
                dto.getPostalCode(),
                dto.getType(),
                dto.getCapacity(),
                0.0,
                LocalDateTime.now());
        return Optional.of(toDTO(containerDAO.save(container)));
    }

    public Optional<ContainerStatusDTO> processSensorUpdate(SensorUpdateDTO dto) {
        Optional<Container> containerOpt = containerDAO.findById(dto.getContainerId());
        if (containerOpt.isEmpty()) {
            return Optional.empty();
        }
        LocalDateTime timestamp = dto.getTimestamp() != null ? dto.getTimestamp() : LocalDateTime.now();
        SensorUpdateDTO toSend = new SensorUpdateDTO(dto.getContainerId(), dto.getCurrentLevel(), timestamp);
        ContainerStatusDTO status = containerGateway.sendSensorUpdate(toSend);

        Container container = containerOpt.get();
        container.setCurrentLevel(dto.getCurrentLevel());
        container.setLastUpdated(timestamp);
        containerDAO.save(container);
        return Optional.of(status);
    }

    public Optional<List<ContainerStatusDTO>> getUsageHistory(String containerId, LocalDate startDate, LocalDate endDate) {
        if (!containerDAO.existsById(containerId)) {
            return Optional.empty();
        }
        return Optional.of(containerGateway.getUsageHistory(containerId, startDate, endDate));
    }

    public List<ContainerZoneStatusDTO> getZoneStatus(String postalCode, LocalDate date) {
        List<Container> containers = (postalCode != null && !postalCode.isBlank())
                ? containerDAO.findByPostalCode(postalCode)
                : containerDAO.findAll();

        Map<String, List<Container>> grouped = containers.stream()
                .collect(Collectors.groupingBy(Container::getPostalCode));

        List<ContainerZoneStatusDTO> zoneStatuses = new ArrayList<>();
        for (Map.Entry<String, List<Container>> entry : grouped.entrySet()) {
            List<ContainerDTO> containerDTOs = entry.getValue().stream().map(this::toDTO).collect(Collectors.toList());
            double avg = entry.getValue().stream().mapToDouble(Container::getCurrentLevel).average().orElse(0.0);
            zoneStatuses.add(new ContainerZoneStatusDTO(entry.getKey(), entry.getValue().size(), Math.round(avg * 100.0) / 100.0, containerDTOs));
        }
        return zoneStatuses;
    }

    private ContainerDTO toDTO(Container c) {
        return new ContainerDTO(
                c.getId(),
                c.getPostalCode(),
                c.getType(),
                c.getCapacity(),
                c.getCurrentLevel(),
                c.getLastUpdated());
    }
}
