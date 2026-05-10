package sn.polytech.actualites.service;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.polytech.actualites.domain.entity.AuthToken;
import sn.polytech.actualites.exception.ResourceNotFoundException;
import sn.polytech.actualites.repository.AuthTokenRepository;

@Service
@Transactional
public class AuthTokenService {

    private final AuthTokenRepository authTokenRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthTokenService(AuthTokenRepository authTokenRepository) {
        this.authTokenRepository = authTokenRepository;
    }

    @Transactional(readOnly = true)
    public List<AuthToken> findAll() {
        return authTokenRepository.findAll();
    }

    @Transactional(readOnly = true)
    public AuthToken findById(Long id) {
        return authTokenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jeton introuvable"));
    }

    @Transactional(readOnly = true)
    public boolean isValid(String value) {
        return value != null && authTokenRepository.findByValueAndActiveTrue(value).isPresent();
    }

    public AuthToken create(String label) {
        byte[] bytes = new byte[24];
        secureRandom.nextBytes(bytes);
        AuthToken token = new AuthToken();
        token.setLabel(label == null || label.isBlank() ? "Jeton SOAP" : label.trim());
        token.setValue(HexFormat.of().formatHex(bytes));
        return authTokenRepository.save(token);
    }

    public void delete(Long id) {
        authTokenRepository.delete(findById(id));
    }
}
