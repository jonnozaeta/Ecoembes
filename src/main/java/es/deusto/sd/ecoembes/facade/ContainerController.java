package es.deusto.sd.ecoembes.facade;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import es.deusto.sd.ecoembes.dto.ContainerDTO;
import es.deusto.sd.ecoembes.dto.CreateContainerDTO;
import es.deusto.sd.ecoembes.dto.SensorUpdateDTO;
import es.deusto.sd.ecoembes.gateway.GatewayException;
import es.deusto.sd.ecoembes.service.AuthService;
import es.deusto.sd.ecoembes.service.ContainerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/containers")
@Tag(name = "Container Controller", description = "REST API for managing containers and sensors")
public class ContainerController {

	private final ContainerService containerService;
	private final AuthService authService;

	public ContainerController(ContainerService containerService, AuthService authService) {
		this.containerService = containerService;
		this.authService = authService;
	}

	@Operation(summary = "createContainer", description = "Create a new container")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "201", description = "Container created"),
		@ApiResponse(responseCode = "400", description = "Invalid input data"),
		@ApiResponse(responseCode = "401", description = "Invalid token"),
		@ApiResponse(responseCode = "409", description = "The container already exists")
	})
	@PostMapping
	public ResponseEntity<?> createContainer(
			@Parameter(description = "Authorization token", required = true)
			@RequestParam("token") String token,
			@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Container to create", required = true)
			@RequestBody(required = false) CreateContainerDTO dto) {

		if (!authService.validateToken(token)) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		String validationError = getCreateValidationError(dto);

		if (validationError != null) {
			return ResponseEntity.badRequest().body(Map.of("error", validationError));
		}

		if (containerService.containerExists(dto.getContainerId())) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}

		ContainerDTO container = containerService.createContainer(dto);

		return new ResponseEntity<>(container, HttpStatus.CREATED);
	}

	@Operation(summary = "sensorUpdate", description = "Receive the fill level reading of a container sensor")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Reading registered"),
		@ApiResponse(responseCode = "400", description = "Invalid reading"),
		@ApiResponse(responseCode = "404", description = "Container not found"),
		@ApiResponse(responseCode = "502", description = "ContSocket is not available")
	})
	@PostMapping("/sensor")
	public ResponseEntity<?> sensorUpdate(
			@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Sensor reading", required = true)
			@RequestBody(required = false) SensorUpdateDTO dto) {

		String validationError = getSensorValidationError(dto);

		if (validationError != null) {
			return ResponseEntity.badRequest().body(Map.of("error", validationError));
		}

		if (!containerService.containerExists(dto.getContainerId())) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}

		try {
			return new ResponseEntity<>(containerService.sensorUpdate(dto), HttpStatus.OK);
		} catch (GatewayException e) {
			return ResponseEntity.status(e.getStatus()).build();
		}
	}

	@Operation(summary = "getContainerUsage", description = "Get the usage history of a container in a date range")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Usage history"),
		@ApiResponse(responseCode = "400", description = "Invalid date range"),
		@ApiResponse(responseCode = "401", description = "Invalid token"),
		@ApiResponse(responseCode = "404", description = "Container not found"),
		@ApiResponse(responseCode = "502", description = "ContSocket is not available")
	})
	@GetMapping("/{containerId}/usage")
	public ResponseEntity<?> getContainerUsage(
			@Parameter(description = "ID of the container", required = true)
			@PathVariable("containerId") String containerId,
			@Parameter(description = "Authorization token", required = true)
			@RequestParam("token") String token,
			@Parameter(description = "Start date (yyyy-MM-dd)", required = false)
			@RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
			@Parameter(description = "End date (yyyy-MM-dd)", required = false)
			@RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

		if (!authService.validateToken(token)) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
			return ResponseEntity.badRequest().body(Map.of("error", "Start date must not be after end date."));
		}

		if (!containerService.containerExists(containerId)) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}

		try {
			return new ResponseEntity<>(containerService.getContainerUsage(containerId, startDate, endDate), HttpStatus.OK);
		} catch (GatewayException e) {
			return ResponseEntity.status(e.getStatus()).build();
		}
	}

	@Operation(summary = "getZoneStatus", description = "Get the status of the containers of a postal code")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Status of the zone"),
		@ApiResponse(responseCode = "400", description = "Invalid parameters"),
		@ApiResponse(responseCode = "401", description = "Invalid token")
	})
	@GetMapping
	public ResponseEntity<?> getZoneStatus(
			@Parameter(description = "Authorization token", required = true)
			@RequestParam("token") String token,
			@Parameter(description = "Postal code", required = true)
			@RequestParam("postalCode") String postalCode,
			@Parameter(description = "Date (yyyy-MM-dd)", required = false)
			@RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

		if (!authService.validateToken(token)) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		if (postalCode.isBlank()) {
			return ResponseEntity.badRequest().body(Map.of("error", "Postal code must not be blank."));
		}

		return new ResponseEntity<>(containerService.getZoneStatus(postalCode), HttpStatus.OK);
	}

	private String getCreateValidationError(CreateContainerDTO dto) {
		if (dto == null) {
			return "Request body is required.";
		}

		if (dto.getContainerId() == null || dto.getContainerId().isBlank()) {
			return "Container id must not be blank.";
		}

		if (dto.getPostalCode() == null || dto.getPostalCode().isBlank()) {
			return "Postal code must not be blank.";
		}

		if (dto.getType() == null) {
			return "Container type is required.";
		}

		if (!Double.isFinite(dto.getCapacity()) || dto.getCapacity() <= 0) {
			return "Capacity must be greater than zero.";
		}

		return null;
	}

	private String getSensorValidationError(SensorUpdateDTO dto) {
		if (dto == null) {
			return "Request body is required.";
		}

		if (dto.getContainerId() == null || dto.getContainerId().isBlank()) {
			return "Container id must not be blank.";
		}

		if (dto.getCurrentLevel() == null || dto.getCurrentLevel() < 0 || dto.getCurrentLevel() > 100) {
			return "Level must be a number between 0 and 100.";
		}

		return null;
	}
}
