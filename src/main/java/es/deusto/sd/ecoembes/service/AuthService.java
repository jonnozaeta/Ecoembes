package es.deusto.sd.ecoembes.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import es.deusto.sd.ecoembes.dao.UserDAO;
import es.deusto.sd.ecoembes.dto.AuthTokenDTO;
import es.deusto.sd.ecoembes.dto.CredentialsDTO;
import es.deusto.sd.ecoembes.entity.User;
import es.deusto.sd.ecoembes.state.SessionStateManager;
import es.deusto.sd.ecoembes.state.SessionStateManager.SessionInfo;

@Service
public class AuthService {

	private final UserDAO userDAO;
	private final SessionStateManager sessionStateManager;

	public AuthService(UserDAO userDAO, SessionStateManager sessionStateManager) {
		this.userDAO = userDAO;
		this.sessionStateManager = sessionStateManager;

		if (userDAO.count() == 0) {
			userDAO.save(new User("admin@ecoembes.es", "admin123", "ADMIN"));
			userDAO.save(new User("operario@ecoembes.es", "operario123", "OPERATOR"));
		}
	}

	public Optional<AuthTokenDTO> login(CredentialsDTO credentials) {
		Optional<User> user = userDAO.findByEmail(credentials.getEmail());

		if (user.isPresent() && user.get().getPassword().equals(credentials.getPassword())) {
			SessionInfo session = sessionStateManager.createSession(user.get().getEmail());

			return Optional.of(new AuthTokenDTO(session.getToken(), session.getEmail(), session.getExpiresAt()));
		} else {
			return Optional.empty();
		}
	}

	public boolean logout(String token) {
		return sessionStateManager.invalidateSession(token);
	}

	public boolean validateToken(String token) {
		return sessionStateManager.isValidToken(token);
	}
}
