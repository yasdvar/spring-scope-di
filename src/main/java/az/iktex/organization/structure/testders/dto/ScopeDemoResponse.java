package az.iktex.organization.structure.testders.dto;

import java.util.UUID;

public record ScopeDemoResponse(
        int singletonHashCode,
        UUID firstPrototypeAuditId,
        UUID secondPrototypeAuditId,
        String requestId
) {
}
