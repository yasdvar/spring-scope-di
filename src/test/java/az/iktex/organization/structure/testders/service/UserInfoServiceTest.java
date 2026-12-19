package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.component.RecentlyViewedUsers;
import az.iktex.organization.structure.testders.component.RequestContext;
import az.iktex.organization.structure.testders.component.UserAuditLog;
import az.iktex.organization.structure.testders.component.UserStatistics;
import az.iktex.organization.structure.testders.dto.UserInfoRequest;
import az.iktex.organization.structure.testders.dto.UserInfoResponse;
import az.iktex.organization.structure.testders.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserInfoServiceTest {

    @SuppressWarnings("unchecked")
    @Test
    void createAndGetUserWorkWithoutSpringContext() {
        UserRepository repository = mock(UserRepository.class);
        ObjectProvider<UserAuditLog> provider = mock(ObjectProvider.class);
        RequestContext requestContext = mock(RequestContext.class);
        RecentlyViewedUsers recentlyViewed = mock(RecentlyViewedUsers.class);
        UserStatistics statistics = mock(UserStatistics.class);
        NotificationService notificationService = mock(NotificationService.class);

        when(provider.getObject()).thenReturn(new UserAuditLog());
        when(requestContext.getRequestId()).thenReturn("req-1234");

        UserInfoRequest req = new UserInfoRequest("Ali", "Aliyev", "ali@example.com");
        UserInfoResponse expected = new UserInfoResponse(1L, "Ali", "Aliyev", "ali@example.com");
        when(repository.save(req)).thenReturn(expected);
        when(repository.findById(1L)).thenReturn(expected);
        when(repository.findAll()).thenReturn(List.of(expected));

        UserInfoService service = new UserInfoService(
                repository, List.of(repository), provider, requestContext, recentlyViewed, statistics);
        service.setNotificationService(notificationService);

        assertEquals(expected, service.createUser(req));
        verify(statistics).incrementCreated();
        verify(notificationService).sendWelcome("ali@example.com");

        assertEquals(expected, service.getUserById(1L));
        verify(recentlyViewed).add(1L);
        verify(statistics).incrementGetById();

        assertEquals(List.of(expected), service.getAllUsers());
    }
}
