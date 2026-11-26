package diary.repository;

import diary.domain.RefreshSession;
import diary.domain.UserAccount; // <--- ДОБАВИТЬ ЭТУ СТРОКУ
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface RefreshSessionRepository extends JpaRepository<RefreshSession, UUID> {
    Optional<RefreshSession> findByToken(String token);
    void deleteByUser(UserAccount user);
}