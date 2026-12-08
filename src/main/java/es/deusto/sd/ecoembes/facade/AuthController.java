package es.deusto.sd.ecoembes.facade;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import es.deusto.sd.ecoembes.dto.AuthTokenDTO;
import es.deusto.sd.ecoembes.dto.CredentialsDTO;
import es.deusto.sd.ecoembes.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth Controller", description = "Login and logout operations")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@Operation(summary = "login", description = "Login with email and password. Returns a token")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Login successful, token returned"),
		@ApiResponse(responseCode = "401", description = "Invalid credentials")
	})
	@PostMapping("/login")
	public ResponseEntity<?> login(
			@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "User credentials", required = true)
			@RequestBody(required = false) CredentialsDTO credentials) {

		if (credentials == null || credentials.getEmail() == null || credentials.getPassword() == null) {
			return ResponseEntity.badRequest().body(Map.of("error", "Email and password are required."));
		}

		Optional<AuthTokenDTO> token = authService.login(credentials);

		if (token.isPresent()) {
			return new ResponseEntity<>(token.get(), HttpStatus.OK);
		} else {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}
	}

	@Operation(summary = "logout", description = "Logout by invalidating the token")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "204", description = "Logout successful"),
		@ApiResponse(responseCode = "401", description = "Invalid token")
	})
	@PostMapping("/logout")
	public ResponseEntity<Void> logout(
			@Parameter(description = "Authorization token", required = true)
			@RequestParam("token") String token) {

		if (authService.logout(token)) {
			return new ResponseEntity<>(HttpStatus.NO_CONTENT);
		} else {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}
	}
}
