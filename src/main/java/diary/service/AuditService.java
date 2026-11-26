package diary.service;

import diary.domain.AuditEvent;
import diary.repository.AuditEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuditService {
    private final AuditEventRepository repo;

    public AuditService(AuditEventRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public void log(String userEmail, String eventType, String entityType, UUID entityId, String description) {
        AuditEvent event = new AuditEvent();
        event.setUserEmail(userEmail);
        event.setEventType(eventType);
        event.setEntityType(entityType);
        event.setEntityId(entityId);
        event.setDescription(description);
        repo.save(event);
    }
}