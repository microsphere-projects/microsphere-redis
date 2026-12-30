package io.microsphere.redis.spring.serializer;

import org.springframework.data.redis.serializer.RedisSerializer;

import java.util.concurrent.TimeUnit;

import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * {@link TimeUnit} {@link EnumSerializer} Test
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
class TimeUnitSerializerTest extends AbstractSerializerTest<TimeUnit> {

    @Override
    protected RedisSerializer<TimeUnit> getSerializer() {
        return new EnumSerializer(TimeUnit.class);
    }

    @Override
    protected TimeUnit getValue() {
        return SECONDS;
    }
}
