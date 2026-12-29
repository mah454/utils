package ir.moke.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.CollectionType;
import tools.jackson.databind.type.MapType;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static tools.jackson.core.StreamReadFeature.INCLUDE_SOURCE_IN_LOCATION;
import static tools.jackson.databind.DeserializationFeature.*;
import static tools.jackson.databind.MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS;
import static tools.jackson.databind.cfg.DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS;
import static tools.jackson.databind.cfg.DateTimeFeature.WRITE_DATES_WITH_ZONE_ID;
import static tools.jackson.databind.cfg.EnumFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL;

public class JsonUtils {

    private static final ObjectMapper objectMapper;

    static {
        objectMapper = JsonMapper.builder()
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

    public static String toJson(Object o) {
        return objectMapper.writeValueAsString(o);
    }

    public static byte[] toBytes(Object o) {
        return objectMapper.writeValueAsBytes(o);
    }


    public static <T> T toObject(String str, Class<T> clazz) {
        return objectMapper.readValue(str, clazz);
    }

    public static <T> T toObject(byte[] bytes, Class<T> clazz) {
        return toObject(new String(bytes), clazz);
    }

    public static <T> T toObject(File file, Class<T> clazz) throws IOException {
        return objectMapper.readValue(file, clazz);
    }

    public static <T> List<Object> toList(String str) {
        TypeReference<List<Object>> typeRef = new TypeReference<>() {
        };
        return objectMapper.readValue(str, typeRef);

    }

    public static <T> List<T> toList(String str, Class<T> elementType) {
        CollectionType type = objectMapper.getTypeFactory().constructCollectionType(List.class, elementType);
        return objectMapper.readValue(str, type);
    }

    public static <T> Set<T> toSet(String str, Class<T> elementType) {
        CollectionType type = objectMapper.getTypeFactory().constructCollectionType(Set.class, elementType);
        return objectMapper.readValue(str, type);
    }

    public static <T> T toObject(String str, String canonicalType) {
        JavaType javaType = objectMapper.getTypeFactory().constructFromCanonical(canonicalType);
        return objectMapper.readValue(str, javaType);
    }

    public static <T> T toObject(String str, JavaType javaType) {
        return objectMapper.readValue(str, javaType);
    }

    public static <T> HashMap<String, T> toMap(String str, Class<? extends Map<String, T>> mapClassType, Class<T> genericType) {
        MapType mapType = objectMapper.getTypeFactory().constructMapType(mapClassType, String.class, genericType);
        return objectMapper.readValue(str, mapType);
    }

    public static <T> Map<String, T> toMap(String str) {
        TypeReference<HashMap<String, T>> typeRef = new TypeReference<>() {
        };
        return objectMapper.readValue(str, typeRef);
    }

    public static void writeToFile(File file, Object object) throws IOException {
        objectMapper.writeValue(file, object);
    }

    public static boolean isJson(String str) {
        try {
            readTree(str);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    public static <T> T convert(Object o, Class<T> clazz) {
        return objectMapper.convertValue(o, clazz);
    }

    public static JsonNode readTree(String str) {
        return objectMapper.readTree(str);
    }

    public static <T> T treeToValue(JsonNode node, Class<T> clazz) {
        return objectMapper.treeToValue(node, clazz);
    }

    public static boolean isNullOrEmpty(JsonNode node) {
        return node.isNull() && node.isEmpty();
    }
}
