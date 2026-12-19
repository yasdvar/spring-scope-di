package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.component.RecentlyViewedUsers;
import az.iktex.organization.structure.testders.component.RequestContext;
import az.iktex.organization.structure.testders.component.UserAuditLog;
import az.iktex.organization.structure.testders.component.UserStatistics;
import az.iktex.organization.structure.testders.dto.UserInfoRequest;
import az.iktex.organization.structure.testders.dto.UserInfoResponse;
import az.iktex.organization.structure.testders.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class UserInfoService {

    private final UserRepository userRepository;
    private final ObjectProvider<UserAuditLog> auditLogProvider;
    private final RequestContext requestContext;
    private final RecentlyViewedUsers recentlyViewedUsers;
    private final UserStatistics userStatistics;
    private NotificationService notificationService;

    public UserInfoService(UserRepository userRepository,
                           List<UserRepository> allRepositories,
                           ObjectProvider<UserAuditLog> auditLogProvider,
                           RequestContext requestContext,
                           RecentlyViewedUsers recentlyViewedUsers,
                           UserStatistics userStatistics) {
        this.userRepository = userRepository;
        this.auditLogProvider = auditLogProvider;
        this.requestContext = requestContext;
        this.recentlyViewedUsers = recentlyViewedUsers;
        this.userStatistics = userStatistics;
        log.info("UserInfoService yaradildi, hashCode={}, repositoryCount={}",
                this.hashCode(), allRepositories.size());
    }

    @Autowired(required = false)
    public void setNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public UserInfoResponse createUser(UserInfoRequest request) {
        UserAuditLog auditLog = auditLogProvider.getObject();
        auditLog.setAction("CREATE_USER");
        log.info("Audit action={} auditId={} createdAt={}",
                auditLog.getAction(), auditLog.getAuditId(), auditLog.getCreatedAt());
        UserInfoResponse saved = userRepository.save(request);
        userStatistics.incrementCreated();
        if (notificationService != null) {
            notificationService.sendWelcome(request.email());
        }
        return saved;
    }

    public UserInfoResponse getUserById(Long id) {
        log.info("[Service] requestId={}", requestContext.getRequestId());
        UserInfoResponse user = userRepository.findById(id);
        recentlyViewedUsers.add(id);
        userStatistics.incrementGetById();
        return user;
    }

    public List<UserInfoResponse> getRecentlyViewed() {
        return recentlyViewedUsers.getIds().stream()
                .map(userRepository::findById)
                .toList();
    }

    public List<UserInfoResponse> getAllUsers() {
        return userRepository.findAll();
    }
}
