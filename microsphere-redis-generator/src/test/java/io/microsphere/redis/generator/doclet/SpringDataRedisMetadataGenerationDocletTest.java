/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.microsphere.redis.generator.doclet;

import io.microsphere.redis.metadata.RedisMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static io.microsphere.logging.LoggerFactory.getLogger;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test for {@link SpringDataRedisMetadataGenerationDoclet}
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see SpringDataRedisMetadataGenerationDoclet
 * @since 1.0.0
 */
class SpringDataRedisMetadataGenerationDocletTest {

    @TempDir
    Path tempDir;

    @Test
    void testWriteMetadataAndCheckConsistency() throws Exception {
        File metadataFile = tempDir.resolve("spring-data-redis-metadata.yaml").toFile();
        SpringDataRedisMetadataGenerationDoclet doclet = newDoclet(metadataFile);

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put(SpringDataRedisMetadataGenerationDoclet.VERSION_KEY, "1.0.0");
        List<Map<String, Object>> methods = new ArrayList<>();
        Map<String, Object> method = new LinkedHashMap<>();
        method.put(SpringDataRedisMetadataGenerationDoclet.INTERFACE_NAME_KEY, "org.example.RedisCommands");
        method.put(SpringDataRedisMetadataGenerationDoclet.INDEX_KEY, 1);
        method.put(SpringDataRedisMetadataGenerationDoclet.METHOD_NAME_KEY, "ping");
        method.put(SpringDataRedisMetadataGenerationDoclet.METHOD_PARAMETER_TYPES_KEY, new String[]{});
        methods.add(method);
        metadata.put(SpringDataRedisMetadataGenerationDoclet.METHODS_KEY, methods);

        writeMetadata(doclet, metadata);

        assertTrue(metadataFile.isFile());
        String content = new String(Files.readAllBytes(metadataFile.toPath()), UTF_8);
        assertTrue(content.contains("version: 1.0.0"));
        assertTrue(content.contains("methodName: ping"));

        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        RedisMetadata loaded = new Yaml(options).loadAs(content, RedisMetadata.class);
        assertNotNull(loaded);
        assertEquals("1.0.0", loaded.getVersion());
        assertEquals(1, loaded.getMethods().size());
        assertEquals("ping", loaded.getMethods().get(0).getMethodName());
    }

    @Test
    void testWriteMetadataFailsWhenTargetCannotBeWritten() throws Exception {
        File metadataFile = tempDir.resolve("missing-dir").resolve("spring-data-redis-metadata.yaml").toFile();
        SpringDataRedisMetadataGenerationDoclet doclet = newDoclet(metadataFile);

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put(SpringDataRedisMetadataGenerationDoclet.VERSION_KEY, "1.0.0");
        metadata.put(SpringDataRedisMetadataGenerationDoclet.METHODS_KEY, new ArrayList<>());

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> writeMetadata(doclet, metadata));
        assertTrue(exception.getCause() instanceof java.io.IOException);
    }

    private static SpringDataRedisMetadataGenerationDoclet newDoclet(File metadataFile) throws Exception {
        SpringDataRedisMetadataGenerationDoclet doclet = new SpringDataRedisMetadataGenerationDoclet();
        setField(doclet, "logger", getLogger(SpringDataRedisMetadataGenerationDoclet.class));
        setField(doclet, "metadataFile", metadataFile);
        return doclet;
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static void writeMetadata(SpringDataRedisMetadataGenerationDoclet doclet, Map<String, Object> metadata) throws Exception {
        Method method = SpringDataRedisMetadataGenerationDoclet.class.getDeclaredMethod("writeSpringDataRedisMetadata", Map.class);
        method.setAccessible(true);
        try {
            method.invoke(doclet, metadata);
        } catch (java.lang.reflect.InvocationTargetException e) {
            if (e.getCause() instanceof Exception) {
                throw (Exception) e.getCause();
            }
            throw e;
        }
    }
}
