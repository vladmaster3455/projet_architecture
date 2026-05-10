package sn.polytech.actualites.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import sn.polytech.actualites.domain.entity.AuthToken;

public interface AuthTokenRepository extends JpaRepository<AuthToken, Long> {

    Optional<AuthToken> findByValueAndActiveTrue(String value);
}
