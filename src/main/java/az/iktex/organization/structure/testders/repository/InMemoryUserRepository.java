package az.iktex.organization.structure.testders.repository;

import az.iktex.organization.structure.testders.component.RequestContext;
import az.iktex.organization.structure.testders.dto.UserInfoRequest;
import az.iktex.organization.structure.testders.dto.UserInfoResponse;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Primary
@Repository
@ConditionalOnProperty(name = "app.repository-type", havingValue = "memory", matchIfMissing = true)
public class InMemoryUserRepository implements UserRepository {

    private final Map<Long, UserInfoResponse> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);
    private final RequestContext requestContext;

    public InMemoryUserRepository(RequestContext requestContext) {
        this.requestContext = requestContext;
        log.info("InMemoryUserRepository yaradildi, hashCode={}", this.hashCode());
    }

    @PostConstruct
    public void init() {
        save(new UserInfoRequest("Ali", "Aliyev", "ali@example.com"));
        save(new UserInfoRequest("Leyla", "Huseynova", "leyla@example.com"));
        save(new UserInfoRequest("Murad", "Mammadov", "murad@example.com"));
        log.info("UserRepository hazirdir, {} user yuklendi", storage.size());
    }

    @PreDestroy
    public void destroy() {
        storage.clear();
        log.info("InMemoryUserRepository baglandi, storage temizlendi");
    }

    @Override
    public UserInfoResponse save(UserInfoRequest request) {
        long id = idGenerator.incrementAndGet();
        UserInfoResponse user = new UserInfoResponse(id, request.name(), request.surname(), request.email());
        storage.put(id, user);
        return user;
    }

    @Override
    public UserInfoResponse findById(Long id) {
        log.info("[Repository] requestId={}", requestContext.getRequestId());
        UserInfoResponse user = storage.get(id);
        if (user == null) {
            throw new NoSuchElementException("User tapilmadi: " + id);
        }
        return user;
    }

    @Override
    public List<UserInfoResponse> findAll() {
        return new ArrayList<>(storage.values());
    }
}
