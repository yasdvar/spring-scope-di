package az.iktex.organization.structure.testders.repository;

import az.iktex.organization.structure.testders.dto.UserInfoRequest;
import az.iktex.organization.structure.testders.dto.UserInfoResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@ConditionalOnProperty(name = "app.repository-type", havingValue = "mock")
public class MockUserRepository implements UserRepository {

    private static final List<UserInfoResponse> MOCK_USERS = List.of(
            new UserInfoResponse(1L, "Mock User", "One", "mock1@example.com"),
            new UserInfoResponse(2L, "Mock User", "Two", "mock2@example.com")
    );

    @Override
    public UserInfoResponse save(UserInfoRequest request) {
        return new UserInfoResponse(99L, "Mock User", request.surname(), request.email());
    }

    @Override
    public UserInfoResponse findById(Long id) {
        return MOCK_USERS.get(0);
    }

    @Override
    public List<UserInfoResponse> findAll() {
        return MOCK_USERS;
    }
}
