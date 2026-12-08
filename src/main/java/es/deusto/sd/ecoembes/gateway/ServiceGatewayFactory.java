package es.deusto.sd.ecoembes.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ServiceGatewayFactory {

	@Value("${gateway.plant.type}")
	private String plantGatewayType;

	@Value("${gateway.container.type}")
	private String containerGatewayType;

	private final PlasSBServiceGateway plasSBGateway;
	private final ContSocketServiceGateway contSocketGateway;

	public ServiceGatewayFactory(PlasSBServiceGateway plasSBGateway, ContSocketServiceGateway contSocketGateway) {
		this.plasSBGateway = plasSBGateway;
		this.contSocketGateway = contSocketGateway;
	}

	public PlantServiceGateway createPlantGateway() {
		switch (plantGatewayType) {
		case "PLASSB":
			return plasSBGateway;
		default:
			throw new IllegalArgumentException("Unknown plant gateway type: " + plantGatewayType);
		}
	}

	public ContainerServiceGateway createContainerGateway() {
		switch (containerGatewayType) {
		case "CONTSOCKET":
			return contSocketGateway;
		default:
			throw new IllegalArgumentException("Unknown container gateway type: " + containerGatewayType);
		}
	}
}
