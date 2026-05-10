package sn.polytech.actualites.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.polytech.actualites.domain.entity.User;
import sn.polytech.actualites.dto.LoginResponse;
import sn.polytech.actualites.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse authenticate(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(User::isEnabled)
                .filter(user -> passwordEncoder.matches(password, user.getPassword()))
                .map(user -> new LoginResponse(true, user.isAdmin(), "Authentification reussie"))
                .orElseGet(() -> new LoginResponse(false, false, "Login ou mot de passe incorrect"));
    }
}
