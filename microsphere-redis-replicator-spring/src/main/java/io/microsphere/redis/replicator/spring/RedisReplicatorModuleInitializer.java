package io.microsphere.redis.replicator.spring;

import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Redis Replicator Module Initializer
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
public interface RedisReplicatorModuleInitializer {

    /**
     * Check whether the current module supports it
     *
     * @param applicationContext {@link ConfigurableApplicationContext}
     * @return {@code true} if supported; otherwise, {@code false}
     */
    boolean supports(ConfigurableApplicationContext applicationContext);

    /**
     * Initializes the Producer module
     *
     * @param applicationContext {@link ConfigurableApplicationContext}
     * @param registry           {@link BeanDefinitionRegistry}
     */
    void initializeProducerModule(ConfigurableApplicationContext applicationContext, BeanDefinitionRegistry registry);

    /**
     * Initializes the Consumer module
     *
     * @param applicationContext {@link ConfigurableApplicationContext}
     * @param registry           {@link BeanDefinitionRegistry}
     */
    void initializeConsumerModule(ConfigurableApplicationContext applicationContext, BeanDefinitionRegistry registry);

}
