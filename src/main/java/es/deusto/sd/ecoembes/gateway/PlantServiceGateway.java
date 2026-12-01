package es.deusto.sd.ecoembes.gateway;

import es.deusto.sd.ecoembes.dto.AllocationDTO;
import es.deusto.sd.ecoembes.dto.AllocationResultDTO;
import es.deusto.sd.ecoembes.dto.PlantCapacityDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service Gateway that calls the PlasSB server REST API.
 * Encapsulates all outbound HTTP communication with PlasSB.
 */
@Component
public class PlantServiceGateway {

    private static final Logger logger = LoggerFactory.getLogger(PlantServiceGateway.class);

    private final RestTemplate restTemplate;
    private final String plassbBaseUrl;

    public PlantServiceGateway(
            RestTemplate restTemplate,
            @Value("${plassb.server.url:http://localhost:8081}") String plassbBaseUrl) {
        this.restTemplate = restTemplate;
        this.plassbBaseUrl = plassbBaseUrl;
    }

    /**
     * Retrieves the list of plants with their current capacity from PlasSB.
     *
     * @param token authentication token
     * @param date  optional target date
     * @return list of PlantCapacityDTO or empty list if PlasSB is unreachable
     */
    public List<PlantCapacityDTO> getPlantsCapacity(String token, LocalDate date) {
        StringBuilder url = new StringBuilder(plassbBaseUrl)
                .append("/api/plants/capacity?token=").append(token);
        if (date != null) {
            url.append("&date=").append(date);
        }
        try {
            ResponseEntity<List<PlantCapacityDTO>> response = restTemplate.exchange(
                    url.toString(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<PlantCapacityDTO>>() {}
            );
            List<PlantCapacityDTO> body = response.getBody();
            return body != null ? body : Collections.emptyList();
        } catch (RestClientException e) {
            logger.warn("PlasSB no disponible al consultar capacidad ({}): {}", plassbBaseUrl, e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Sends a waste allocation request to the PlasSB server.
     *
     * @param plantId target plant ID
     * @param dto     allocation payload
     * @param token   authentication token
     * @return AllocationResultDTO if PlasSB accepted it, or empty if unreachable/rejected
     */
    public Optional<AllocationResultDTO> allocateWaste(String plantId, AllocationDTO dto, String token) {
        String url = plassbBaseUrl + "/api/plants/" + plantId + "/allocate?token=" + token;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<AllocationDTO> request = new HttpEntity<>(dto, headers);
        try {
            ResponseEntity<AllocationResultDTO> response =
                    restTemplate.postForEntity(url, request, AllocationResultDTO.class);
            return Optional.ofNullable(response.getBody());
        } catch (RestClientException e) {
            logger.warn("No se pudo delegar la asignación a PlasSB ({}): {}", plassbBaseUrl, e.getMessage());
            return Optional.empty();
        }
    }
}
