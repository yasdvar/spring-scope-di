package az.iktex.organization.structure.testders.component;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.ApplicationScope;

import java.util.concurrent.atomic.AtomicLong;

@Component
@ApplicationScope
public class UserStatistics {

    private final AtomicLong createdCount = new AtomicLong(0);
    private final AtomicLong getByIdCount = new AtomicLong(0);

    public void incrementCreated() {
        createdCount.incrementAndGet();
    }

    public void incrementGetById() {
        getByIdCount.incrementAndGet();
    }

    public long getCreatedCount() {
        return createdCount.get();
    }

    public long getGetByIdCount() {
        return getByIdCount.get();
    }
}
