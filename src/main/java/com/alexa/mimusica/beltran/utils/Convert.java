package com.alexa.mimusica.beltran.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class Convert {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};
    private static final TypeReference<List<Map<String, Object>>> MAP_LIST_TYPE = new TypeReference<>() {};

    private Convert() {
    }

    /**
     * Convierte una Cancion (o cualquier POJO) a Map<String, Object>.
     */
    public static Map<String, Object> toMap(Object object) {
        if (object == null) {
            return Collections.emptyMap();
        }
        return MAPPER.convertValue(object, MAP_TYPE);
    }

    /**
     * Convierte una lista de Cancion (u otros POJOs) a List>.
     */
    public static List<Map<String, Object>> toMapList(List<?> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return MAPPER.convertValue(list, MAP_LIST_TYPE);
    }

    public static <T> T fromMap(Map<String, Object> map, Class<T> targetClass) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        return MAPPER.convertValue(map, targetClass);
    }

    /**
     * Convierte un Object (por ejemplo, de Firestore) a un tipo T usando Class<T>.
     */
    public static <T> T toObject(Object value, Class<T> targetClass) {
        if (value == null || targetClass == null) {
            return null;
        }
        return MAPPER.convertValue(value, targetClass);
    }

    /**
     * Convierte un Object (por ejemplo, de Firestore) a List<T>.
     */
    public static <T> List<T> toList(Object value, Class<T> elementClass) {
        if (value == null || elementClass == null) {
            return Collections.emptyList();
        }
        if (value instanceof List<?> rawList && rawList.isEmpty()) {
            return Collections.emptyList();
        }
        var listType = MAPPER.getTypeFactory().constructCollectionType(List.class, elementClass);
        return MAPPER.convertValue(value, listType);
    }
}
