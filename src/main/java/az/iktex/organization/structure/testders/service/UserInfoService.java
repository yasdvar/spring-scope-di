package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.component.UserAuditLog;
import az.iktex.organization.structure.testders.dto.UserInfoRequest;
import az.iktex.organization.structure.testders.dto.UserInfoResponse;
import az.iktex.organization.structure.testders.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class UserInfoService {

    private final UserRepository userRepository;
    private final ObjectProvider<UserAuditLog> auditLogProvider;

    public UserInfoService(UserRepository userRepository,
                           ObjectProvider<UserAuditLog> auditLogProvider) {
        this.userRepository = userRepository;
        this.auditLogProvider = auditLogProvider;
        log.info("UserInfoService yaradildi, hashCode={}", this.hashCode());
    }

    public UserInfoResponse createUser(UserInfoRequest request) {
        UserAuditLog auditLog = auditLogProvider.getObject();
        auditLog.setAction("CREATE_USER");
        log.info("Audit action={} auditId={} createdAt={}",
                auditLog.getAction(), auditLog.getAuditId(), auditLog.getCreatedAt());
        return userRepository.save(request);
    }

    public UserInfoResponse getUserById(Long id) {
        return userRepository.findById(id);
    }

    public List<UserInfoResponse> getAllUsers() {
        return userRepository.findAll();
    }
}
