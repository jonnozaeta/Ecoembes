package es.deusto.sd.ecoembes.state;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class SessionStateManager {

	public static class SessionInfo {

		private String token;
		private String email;
		private LocalDateTime expiresAt;

		public SessionInfo(String token, String email, LocalDateTime expiresAt) {
			this.token = token;
			this.email = email;
			this.expiresAt = expiresAt;
		}

		public String getToken() {
			return token;
		}

		public String getEmail() {
			return email;
		}

		public LocalDateTime getExpiresAt() {
			return expiresAt;
		}

		public boolean isExpired() {
			return LocalDateTime.now().isAfter(expiresAt);
		}
	}

	private Map<String, SessionInfo> activeSessions = new ConcurrentHashMap<>();

	public SessionInfo createSession(String email) {
		String token = UUID.randomUUID().toString();
		SessionInfo session = new SessionInfo(token, email, LocalDateTime.now().plusHours(24));
		activeSessions.put(token, session);

		return session;
	}

	public boolean isValidToken(String token) {
		if (token == null) {
			return false;
		}

		SessionInfo session = activeSessions.get(token);

		if (session == null) {
			return false;
		}

		if (session.isExpired()) {
			activeSessions.remove(token);
			return false;
		}

		return true;
	}

	public boolean invalidateSession(String token) {
		if (token == null) {
			return false;
		}

		return activeSessions.remove(token) != null;
	}
}
