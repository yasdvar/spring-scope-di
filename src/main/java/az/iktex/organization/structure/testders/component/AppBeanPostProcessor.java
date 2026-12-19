package az.iktex.organization.structure.testders.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AppBeanPostProcessor implements BeanPostProcessor {

    private static final String BASE_PACKAGE = "az.iktex";

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if (isProjectBean(bean)) {
            log.info("[BPP BEFORE] {} ({})", beanName, bean.getClass().getSimpleName());
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (isProjectBean(bean)) {
            log.info("[BPP AFTER] {} ({})", beanName, bean.getClass().getSimpleName());
        }
        return bean;
    }

    private boolean isProjectBean(Object bean) {
        return bean.getClass().getPackageName().startsWith(BASE_PACKAGE);
    }
}
