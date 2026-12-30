package io.microsphere.redis.spring.serializer;

import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.serializer.RedisSerializer;

import static io.microsphere.redis.spring.serializer.ExpirationSerializer.EXPIRATION_SERIALIZER;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.springframework.data.redis.core.types.Expiration.from;

/**
 * {@link ExpirationSerializer}
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
class ExpirationSerializerTest extends AbstractSerializerTest<Expiration> {

    @Override
    protected RedisSerializer<Expiration> getSerializer() {
        return EXPIRATION_SERIALIZER;
    }

    @Override
    protected Expiration getValue() {
        return from(1, SECONDS);
    }

    protected Object getTestData(Expiration value) {
        return value.getExpirationTimeInMilliseconds();
    }
}
