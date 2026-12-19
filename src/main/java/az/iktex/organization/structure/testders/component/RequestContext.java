package az.iktex.organization.structure.testders.component;

import lombok.Getter;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.util.UUID;

@Component
@RequestScope
@Getter
public class RequestContext {

    private final String requestId;
    private final long startTime;

    public RequestContext() {
        this.requestId = UUID.randomUUID().toString().substring(0, 8);
        this.startTime = System.currentTimeMillis();
    }
}
