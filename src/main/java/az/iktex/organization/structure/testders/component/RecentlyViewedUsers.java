package az.iktex.organization.structure.testders.component;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

@Slf4j
@Component
@SessionScope
public class RecentlyViewedUsers {

    private static final int MAX_SIZE = 5;
    private final Deque<Long> userIds = new LinkedList<>();

    public synchronized void add(Long userId) {
        userIds.remove(userId);
        userIds.addFirst(userId);
        while (userIds.size() > MAX_SIZE) {
            userIds.removeLast();
        }
    }

    public synchronized List<Long> getIds() {
        return new ArrayList<>(userIds);
    }

    @PreDestroy
    public void destroy() {
        log.info("RecentlyViewedUsers session baglandi, {} id silindi", userIds.size());
        userIds.clear();
    }
}
