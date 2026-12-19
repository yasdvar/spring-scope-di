package az.iktex.organization.structure.testders.component;

import jakarta.annotation.PreDestroy;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Component
@Scope("prototype")
@Getter
public class UserAuditLog {

    private final UUID auditId;
    private final LocalDateTime createdAt;

    @Setter
    private String action;

    public UserAuditLog() {
        this.auditId = UUID.randomUUID();
        this.createdAt = LocalDateTime.now();
        log.info("UserAuditLog yaradildi: {}", auditId);
    }

    @PreDestroy
    public void destroy() {
        log.info("UserAuditLog silindi: {}", auditId);
    }
}
