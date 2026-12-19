package az.iktex.organization.structure.testders.repository;

import az.iktex.organization.structure.testders.dto.UserInfoRequest;
import az.iktex.organization.structure.testders.dto.UserInfoResponse;

import java.util.List;

public interface UserRepository {
    UserInfoResponse save(UserInfoRequest request);

    UserInfoResponse findById(Long id);

    List<UserInfoResponse> findAll();
}
