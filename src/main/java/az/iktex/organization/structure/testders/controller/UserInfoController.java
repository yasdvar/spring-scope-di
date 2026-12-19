package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.component.RequestContext;
import az.iktex.organization.structure.testders.dto.UserInfoRequest;
import az.iktex.organization.structure.testders.dto.UserInfoResponse;
import az.iktex.organization.structure.testders.service.UserInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/user-info")
public class UserInfoController {

    private final UserInfoService userInfoService;
    private final RequestContext requestContext;

    public UserInfoController(UserInfoService userInfoService, RequestContext requestContext) {
        this.userInfoService = userInfoService;
        this.requestContext = requestContext;
        log.info("UserInfoController yaradildi, hashCode={}", this.hashCode());
    }

    @PostMapping("/create")
    public ResponseEntity<UserInfoResponse> createUser(@RequestBody UserInfoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userInfoService.createUser(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserInfoResponse> getUserById(@PathVariable Long id) {
        log.info("[Controller] requestId={} proxyClass={}",
                requestContext.getRequestId(), requestContext.getClass());
        UserInfoResponse response = userInfoService.getUserById(id);
        long elapsedMs = System.currentTimeMillis() - requestContext.getStartTime();
        log.info("[Controller] requestId={} duration={}ms",
                requestContext.getRequestId(), elapsedMs);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<UserInfoResponse>> getRecentlyViewed() {
        return ResponseEntity.ok(userInfoService.getRecentlyViewed());
    }

    @GetMapping("/all")
    public ResponseEntity<List<UserInfoResponse>> getAllUsers() {
        return ResponseEntity.ok(userInfoService.getAllUsers());
    }
}
