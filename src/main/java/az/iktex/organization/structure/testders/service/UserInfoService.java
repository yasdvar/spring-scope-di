package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.dto.UserInfoRequest;
import az.iktex.organization.structure.testders.dto.UserInfoResponse;
import az.iktex.organization.structure.testders.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class UserInfoService {

    private final UserRepository userRepository;

    public UserInfoService(UserRepository userRepository) {
        this.userRepository = userRepository;
        log.info("UserInfoService yaradildi, hashCode={}", this.hashCode());
    }

    public UserInfoResponse createUser(UserInfoRequest request) {
        return userRepository.save(request);
    }

    public UserInfoResponse getUserById(Long id) {
        return userRepository.findById(id);
    }

    public List<UserInfoResponse> getAllUsers() {
        return userRepository.findAll();
    }
}
