package io.microsphere.redis.spring.interceptor;

import io.microsphere.annotation.Nullable;
import org.springframework.core.Ordered;

import java.lang.reflect.Method;

/**
 * SPI interface for intercepting Redis method invocations at a given target type (e.g.
 * {@link org.springframework.data.redis.connection.RedisConnection} or
 * {@link org.springframework.data.redis.connection.RedisCommands}).
 * Implementations are collected by {@link InterceptingRedisConnectionInvocationHandler} and
 * invoked before and after each Redis method call.
 *
 * <p>All methods have default no-op implementations so that implementers only need to override
 * the phases they care about.
 *
 * <h3>Example Usage</h3>
 * <pre>{@code
 *   @Component
 *   public class TimingRedisMethodInterceptor implements RedisMethodInterceptor<RedisCommands> {
 *
 *       @Override
 *       public void beforeExecute(RedisMethodContext<RedisCommands> context) {
 *           context.start();
 *       }
 *
 *       @Override
 *       public void afterExecute(RedisMethodContext<RedisCommands> context,
 *                                Object result, Throwable failure) {
 *           context.stop();
 *           System.out.println(context.getMethod().getName()
 *               + " took " + context.getDuration(TimeUnit.MILLISECONDS) + " ms");
 *       }
 *
 *       @Override
 *       public int getOrder() { return Ordered.LOWEST_PRECEDENCE; }
 *   }
 * }</pre>
 *
 * @param <T> The target type of the Redis interface
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see RedisMethodContext
 * @since 1.0.0
 */
public interface RedisMethodInterceptor<T> extends Ordered {

    /**
     * Intercepts the method of the target Redis instance before execution.
     *
     * @param context {@link RedisMethodContext}
     * @throws Throwable if a method implementation throws an exception
     */
    default void beforeExecute(RedisMethodContext<T> context) throws Throwable {
        beforeExecute(context.getTarget(), context.getMethod(), context.getArgs(), context.getSourceBeanName());
    }

    /**
     * Intercepts the method of the target Redis instance before execution.
     *
     * @param target         the target Redis instance
     * @param method         the {@link Method} being executed on the target Redis instance
     * @param args           the arguments of the {@link Method} being executed
     * @param sourceBeanName the optional Spring bean name of the source bean
     * @throws Throwable if a method implementation throws an exception
     */
    default void beforeExecute(T target, Method method, Object[] args, @Nullable String sourceBeanName) throws Throwable {
    }

    /**
     * Intercepts the method of the target Redis instance after execution.
     *
     * @param context {@link RedisMethodContext}
     * @param result  the nullable execution result of the target Redis instance method
     * @param failure the nullable {@link Throwable} caused by the Redis method execution
     * @throws Throwable if a method implementation throws an exception
     */
    default void afterExecute(RedisMethodContext<T> context, @Nullable Object result, @Nullable Throwable failure) throws Throwable {
        afterExecute(context.getTarget(), context.getMethod(), context.getArgs(), context.getSourceBeanName(), result, failure);
    }

    /**
     * Intercepts the method of the target Redis instance after execution.
     *
     * @param target         the target Redis instance
     * @param method         the {@link Method} that was executed on the target Redis instance
     * @param args           the arguments of the {@link Method} that was executed
     * @param sourceBeanName the optional Spring bean name of the source bean
     * @param result         the nullable execution result of the target Redis instance method
     * @param failure        the nullable {@link Throwable} caused by the Redis method execution
     * @throws Throwable if a method implementation throws an exception
     */
    default void afterExecute(T target, Method method, Object[] args, @Nullable String sourceBeanName,
                              @Nullable Object result, @Nullable Throwable failure) throws Throwable {
    }

    /**
     * Handles an interception error.
     *
     * @param context {@link RedisMethodContext}
     * @param before  if {@code true}, it indicates that the error occurred in {@link #beforeExecute(RedisMethodContext)}; otherwise, it occurred in {@link #afterExecute(RedisMethodContext, Object, Throwable)}
     * @param result  the nullable execution result of the target Redis instance method
     * @param failure the nullable {@link Throwable} caused by the Redis method execution
     * @param error   the {@link Throwable} caused by interception
     */
    default void handleError(RedisMethodContext<T> context, boolean before, @Nullable Object result,
                             @Nullable Throwable failure, Throwable error) {
    }
}
