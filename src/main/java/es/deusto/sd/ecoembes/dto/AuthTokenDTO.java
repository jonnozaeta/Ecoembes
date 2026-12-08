package es.deusto.sd.ecoembes.dto;

import java.time.LocalDateTime;

public class AuthTokenDTO {

	private String token;
	private String email;
	private LocalDateTime expiresAt;

	public AuthTokenDTO() { }

	public AuthTokenDTO(String token, String email, LocalDateTime expiresAt) {
		this.token = token;
		this.email = email;
		this.expiresAt = expiresAt;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public LocalDateTime getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(LocalDateTime expiresAt) {
		this.expiresAt = expiresAt;
	}
}
