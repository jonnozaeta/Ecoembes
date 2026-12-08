package es.deusto.sd.ecoembes.gateway;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import es.deusto.sd.ecoembes.dto.AllocationDTO;
import es.deusto.sd.ecoembes.dto.AllocationResultDTO;
import es.deusto.sd.ecoembes.dto.PlantCapacityDTO;

@Component
public class PlasSBServiceGateway implements PlantServiceGateway {

	private RestTemplate restTemplate = new RestTemplate();

	@Value("${gateway.plant.plassb.url}")
	private String baseUrl;

	@Override
	public List<PlantCapacityDTO> getPlantsCapacity(LocalDate date) {
		String url = baseUrl + "/api/plants/capacity?date=" + date;

		try {
			PlantCapacityDTO[] plants = restTemplate.getForObject(url, PlantCapacityDTO[].class);

			return Arrays.asList(plants);
		} catch (HttpStatusCodeException e) {
			throw new GatewayException(e.getStatusCode().value(), "PlasSB error: " + e.getMessage());
		} catch (RestClientException e) {
			throw new GatewayException(502, "PlasSB is not available");
		}
	}

	@Override
	public AllocationResultDTO allocate(String plantId, AllocationDTO dto) {
		String url = baseUrl + "/api/plants/" + plantId + "/allocations";

		try {
			return restTemplate.postForObject(url, dto, AllocationResultDTO.class);
		} catch (HttpStatusCodeException e) {
			throw new GatewayException(e.getStatusCode().value(), "PlasSB error: " + e.getMessage());
		} catch (RestClientException e) {
			throw new GatewayException(502, "PlasSB is not available");
		}
	}
}
