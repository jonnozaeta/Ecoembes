package es.deusto.sd.ecoembes.service;

import es.deusto.sd.ecoembes.entity.User;
import es.deusto.sd.ecoembes.dto.AuthTokenDTO;
import es.deusto.sd.ecoembes.dto.CredentialsDTO;
import es.deusto.sd.ecoembes.dao.UserDAO;
import es.deusto.sd.ecoembes.state.SessionStateManager;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserDAO userDAO;
    private final SessionStateManager sessionStateManager;

    public AuthService(UserDAO userDAO, SessionStateManager sessionStateManager) {
        this.userDAO = userDAO;
        this.sessionStateManager = sessionStateManager;
    }

    @PostConstruct
    public void seedInitialUsers() {
        if (userDAO.count() == 0) {
            userDAO.save(new User("admin@ecoembes.es", "admin123", "ADMIN"));
            userDAO.save(new User("operario@ecoembes.es", "operario123", "OPERATOR"));
        }
    }

    public Optional<AuthTokenDTO> authenticate(CredentialsDTO credentials) {
        if (credentials == null || credentials.getEmail() == null || credentials.getPassword() == null) {
            return Optional.empty();
        }
        Optional<User> userOpt = userDAO.findByEmail(credentials.getEmail());
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(credentials.getPassword())) {
            SessionStateManager.SessionInfo session = sessionStateManager.createSession(userOpt.get().getEmail());
            return Optional.of(new AuthTokenDTO(session.getToken(), session.getEmail(), session.getExpiresAt()));
        }
        return Optional.empty();
    }

    public boolean logout(String token) {
        return sessionStateManager.invalidateSession(token);
    }

    public boolean validateToken(String token) {
        return sessionStateManager.isValidToken(token);
    }
}
