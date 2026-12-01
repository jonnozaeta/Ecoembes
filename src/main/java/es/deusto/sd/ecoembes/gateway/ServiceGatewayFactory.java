package es.deusto.sd.ecoembes.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ServiceGatewayFactory {

    private final RestTemplate restTemplate;
    private final String plantGatewayType;
    private final String plasSBBaseUrl;
    private final String containerGatewayType;
    private final String contSocketHost;
    private final int contSocketPort;

    public ServiceGatewayFactory(
            RestTemplate restTemplate,
            @Value("${gateway.plant.type}") String plantGatewayType,
            @Value("${gateway.plant.plassb.url}") String plasSBBaseUrl,
            @Value("${gateway.container.type}") String containerGatewayType,
            @Value("${gateway.container.contsocket.host}") String contSocketHost,
            @Value("${gateway.container.contsocket.port}") int contSocketPort) {
        this.restTemplate = restTemplate;
        this.plantGatewayType = plantGatewayType;
        this.plasSBBaseUrl = plasSBBaseUrl;
        this.containerGatewayType = containerGatewayType;
        this.contSocketHost = contSocketHost;
        this.contSocketPort = contSocketPort;
    }

    public PlantServiceGateway createPlantGateway() {
        switch (plantGatewayType.toUpperCase()) {
            case "PLASSB":
                return new PlasSBServiceGateway(restTemplate, plasSBBaseUrl);
            default:
                throw new IllegalArgumentException("Tipo de gateway de plantas no soportado: " + plantGatewayType);
        }
    }

    public ContainerServiceGateway createContainerGateway() {
        switch (containerGatewayType.toUpperCase()) {
            case "CONTSOCKET":
                return new ContSocketServiceGateway(contSocketHost, contSocketPort);
            default:
                throw new IllegalArgumentException("Tipo de gateway de contenedores no soportado: " + containerGatewayType);
        }
    }
}
