package es.deusto.sd.ecoembes.gateway;

import es.deusto.sd.ecoembes.dto.AllocationDTO;
import es.deusto.sd.ecoembes.dto.AllocationResultDTO;
import es.deusto.sd.ecoembes.dto.PlantCapacityDTO;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;

public class PlasSBServiceGateway implements PlantServiceGateway {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PlasSBServiceGateway(RestTemplate restTemplate, String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    @Override
    public List<PlantCapacityDTO> getPlantsCapacity(LocalDate date) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl).path("/api/plants/capacity");
        if (date != null) {
            builder.queryParam("date", date);
        }
        try {
            List<PlantCapacityDTO> body = restTemplate.exchange(
                    builder.build().toUri(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<PlantCapacityDTO>>() {}).getBody();
            return body != null ? body : List.of();
        } catch (HttpStatusCodeException e) {
            throw new GatewayException(e.getStatusCode().value(), "PlasSB respondió " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            throw new GatewayException(502, "PlasSB no disponible", e);
        }
    }

    @Override
    public AllocationResultDTO allocate(String plantId, AllocationDTO dto) {
        String url = UriComponentsBuilder.fromUriString(baseUrl)
                .path("/api/plants/{plantId}/allocations")
                .buildAndExpand(plantId)
                .toUriString();
        try {
            AllocationResultDTO body = restTemplate.postForObject(url, dto, AllocationResultDTO.class);
            if (body == null) {
                throw new GatewayException(502, "Respuesta vacía de PlasSB");
            }
            return body;
        } catch (HttpStatusCodeException e) {
            throw new GatewayException(e.getStatusCode().value(), "PlasSB respondió " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            throw new GatewayException(502, "PlasSB no disponible", e);
        }
    }
}
