package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.component.RequestContext;
import az.iktex.organization.structure.testders.component.UserAuditLog;
import az.iktex.organization.structure.testders.component.UserStatistics;
import az.iktex.organization.structure.testders.dto.ScopeDemoResponse;
import az.iktex.organization.structure.testders.dto.StatsResponse;
import az.iktex.organization.structure.testders.service.UserInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ScopeDemoController {

    private final UserInfoService userInfoService;
    private final ObjectProvider<UserAuditLog> auditLogProvider;
    private final RequestContext requestContext;
    private final UserStatistics userStatistics;

    @GetMapping("/scope-demo")
    public ResponseEntity<ScopeDemoResponse> scopeDemo() {
        UserAuditLog first = auditLogProvider.getObject();
        UserAuditLog second = auditLogProvider.getObject();
        return ResponseEntity.ok(new ScopeDemoResponse(
                userInfoService.hashCode(),
                first.getAuditId(),
                second.getAuditId(),
                requestContext.getRequestId()
        ));
    }

    @GetMapping("/stats")
    public ResponseEntity<StatsResponse> stats() {
        return ResponseEntity.ok(new StatsResponse(
                userStatistics.getCreatedCount(),
                userStatistics.getGetByIdCount()
        ));
    }
}
