package es.deusto.sd.ecoembes.facade;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import es.deusto.sd.ecoembes.dto.AllocationDTO;
import es.deusto.sd.ecoembes.gateway.GatewayException;
import es.deusto.sd.ecoembes.service.AuthService;
import es.deusto.sd.ecoembes.service.ContainerService;
import es.deusto.sd.ecoembes.service.PlantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/plants")
@Tag(name = "Plant Controller", description = "REST API for plant capacity and waste allocation")
public class PlantController {

	private final PlantService plantService;
	private final ContainerService containerService;
	private final AuthService authService;

	public PlantController(PlantService plantService, ContainerService containerService, AuthService authService) {
		this.plantService = plantService;
		this.containerService = containerService;
		this.authService = authService;
	}

	@Operation(summary = "getPlantsCapacity", description = "Get the total, used and available capacity of the plants")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Capacity of the plants"),
		@ApiResponse(responseCode = "400", description = "Invalid parameters"),
		@ApiResponse(responseCode = "401", description = "Invalid token"),
		@ApiResponse(responseCode = "502", description = "PlasSB is not available")
	})
	@GetMapping("/capacity")
	public ResponseEntity<?> getPlantsCapacity(
			@Parameter(description = "Authorization token", required = true)
			@RequestParam("token") String token,
			@Parameter(description = "Date (yyyy-MM-dd)", required = false)
			@RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

		if (!authService.validateToken(token)) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		if (date == null) {
			date = LocalDate.now();
		}

		try {
			return new ResponseEntity<>(plantService.getPlantsCapacity(date), HttpStatus.OK);
		} catch (GatewayException e) {
			return ResponseEntity.status(e.getStatus()).build();
		}
	}

	@Operation(summary = "allocate", description = "Allocate the waste of a container to a plant")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "201", description = "Allocation created"),
		@ApiResponse(responseCode = "400", description = "Invalid input data"),
		@ApiResponse(responseCode = "401", description = "Invalid token"),
		@ApiResponse(responseCode = "404", description = "Plant or container not found"),
		@ApiResponse(responseCode = "409", description = "Plant capacity exceeded"),
		@ApiResponse(responseCode = "502", description = "PlasSB is not available")
	})
	@PostMapping("/{plantId}/allocations")
	public ResponseEntity<?> allocate(
			@Parameter(description = "ID of the plant", required = true)
			@PathVariable("plantId") String plantId,
			@Parameter(description = "Authorization token", required = true)
			@RequestParam("token") String token,
			@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Allocation data", required = true)
			@RequestBody(required = false) AllocationDTO dto) {

		if (!authService.validateToken(token)) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		String validationError = getValidationError(dto);

		if (validationError != null) {
			return ResponseEntity.badRequest().body(Map.of("error", validationError));
		}

		if (!containerService.containerExists(dto.getContainerId())) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}

		try {
			return new ResponseEntity<>(plantService.allocate(plantId, dto), HttpStatus.CREATED);
		} catch (GatewayException e) {
			return ResponseEntity.status(e.getStatus()).build();
		}
	}

	private String getValidationError(AllocationDTO dto) {
		if (dto == null) {
			return "Request body is required.";
		}

		if (dto.getContainerId() == null || dto.getContainerId().isBlank()) {
			return "Container id must not be blank.";
		}

		if (!Double.isFinite(dto.getWasteAmount()) || dto.getWasteAmount() <= 0) {
			return "Waste amount must be greater than zero.";
		}

		if (dto.getWasteType() == null) {
			return "Waste type is required.";
		}

		return null;
	}
}
