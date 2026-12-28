package ir.moke.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.type.CollectionType;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import static tools.jackson.core.StreamReadFeature.INCLUDE_SOURCE_IN_LOCATION;
import static tools.jackson.databind.DeserializationFeature.*;
import static tools.jackson.databind.MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS;
import static tools.jackson.databind.cfg.DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS;
import static tools.jackson.databind.cfg.DateTimeFeature.WRITE_DATES_WITH_ZONE_ID;
import static tools.jackson.databind.cfg.EnumFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL;

public class YamlUtils {

    private static final ObjectMapper objectMapper;

    static {
        objectMapper = YAMLMapper.builder()
                .enable(ACCEPT_CASE_INSENSITIVE_ENUMS)
                .enable(INCLUDE_SOURCE_IN_LOCATION)
                .enable(ACCEPT_SINGLE_VALUE_AS_ARRAY)
                .enable(USE_JAVA_ARRAY_FOR_JSON_ARRAY)
                .disable(FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(FAIL_ON_IGNORED_PROPERTIES)
                .enable(READ_UNKNOWN_ENUM_VALUES_AS_NULL)
                .disable(WRITE_DATES_AS_TIMESTAMPS)
                .enable(WRITE_DATES_WITH_ZONE_ID)
                .changeDefaultPropertyInclusion(inclusion -> inclusion.withValueInclusion(JsonInclude.Include.NON_NULL))
                .build();
    }

    public static String toYaml(Object o) {
        return objectMapper.writeValueAsString(o);
    }

    public static <T> T toObject(String str, Class<T> clazz) {
        return objectMapper.readValue(str, clazz);
    }

    public static <T> T toObject(byte[] bytes, Class<T> clazz) {
        return toObject(new String(bytes), clazz);
    }

    public static <T> T toObject(File file, Class<T> clazz) {
        return objectMapper.readValue(file, clazz);
    }

    public static <T> T toObject(Path path, Class<T> clazz) {
        return objectMapper.readValue(path.toFile(), clazz);
    }

    public static <T> List<T> toList(String str, Class<T> elementType) {
        CollectionType type = objectMapper.getTypeFactory().constructCollectionType(List.class, elementType);
        return objectMapper.readValue(str, type);
    }

    public static <T> Set<T> toSet(String str, Class<T> elementType) {
        CollectionType type = objectMapper.getTypeFactory().constructCollectionType(Set.class, elementType);
        return objectMapper.readValue(str, type);
    }

    public static void writeToFile(File file, Object object) {
        objectMapper.writeValue(file, object);
    }

    public static Properties loadAsProperties(File file) {
        Properties props = new Properties();
        Map<String, Object> yamlMap = objectMapper.readValue(file, new TypeReference<>() {
        });
        flattenMap("", yamlMap, props);
        return props;
    }

    public static Properties loadAsProperties(InputStream is) {
        Properties props = new Properties();
        try {
            BufferedInputStream bufferedInputStream = new BufferedInputStream(is);
            byte[] bytes = bufferedInputStream.readAllBytes();
            Map<String, Object> yamlMap = objectMapper.readValue(bytes, new TypeReference<>() {
            });
            flattenMap("", yamlMap, props);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return props;
    }

    @SuppressWarnings("unchecked")
    private static void flattenMap(String prefix, Map<String, Object> map, Properties props) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = normalizeKey(prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey());
            Object value = entry.getValue();

            if (value instanceof Map) {
                flattenMap(key, (Map<String, Object>) value, props);
            } else if (value instanceof List<?> list) {
                for (int i = 0; i < list.size(); i++) {
                    Object item = list.get(i);
                    if (item instanceof Map) {
                        flattenMap(key + "[" + i + "]", (Map<String, Object>) item, props);
                    } else {
                        props.put(key + "[" + i + "]", item);
                    }
                }
            } else {
                props.put(key, value == null ? "" : String.valueOf(value));
            }
        }
    }

    private static String normalizeKey(String key) {
        // make dash/underscore/dot interchangeable → all to dot
        return key.replace("-", ".").replace("_", ".");
    }
}
