package com.wurtzitane.vivisection.common.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

final class VivisectionJsonConfigIO {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private VivisectionJsonConfigIO() {
    }

    static VivisectionConfigData read(File file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            VivisectionConfigData data = GSON.fromJson(reader, VivisectionConfigData.class);
            return data == null ? new VivisectionConfigData() : data;
        }
    }

    static void write(File file, VivisectionConfigData data) throws IOException {
        ensureParent(file);
        try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            GSON.toJson(data, writer);
        }
    }

    static void writeDefaults(File file) throws IOException {
        write(file, new VivisectionConfigData());
    }

    static void writeSchema(File file) throws IOException {
        ensureParent(file);
        JsonObject schema = new JsonObject();
        schema.addProperty("$schema", "http://json-schema.org/draft-07/schema#");
        schema.addProperty("title", "Vivisection 1.12.2 Config");
        schema.addProperty("type", "object");
        schema.add("properties", describeType(VivisectionConfigData.class, null));
        try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            GSON.toJson(schema, writer);
        }
    }

    private static JsonObject describeType(Type type, Class<?> rawClass) {
        if (type instanceof ParameterizedType) {
            ParameterizedType parameterizedType = (ParameterizedType) type;
            Type rawType = parameterizedType.getRawType();
            if (rawType == List.class) {
                JsonObject schema = new JsonObject();
                schema.addProperty("type", "array");
                Type[] arguments = parameterizedType.getActualTypeArguments();
                schema.add("items", describeValue(arguments.length == 0 ? Object.class : arguments[0]));
                return schema;
            }
            if (rawType == Map.class) {
                JsonObject schema = new JsonObject();
                schema.addProperty("type", "object");
                schema.add("additionalProperties", describeValue(parameterizedType.getActualTypeArguments()[1]));
                return schema;
            }
        }

        Class<?> clazz = rawClass;
        if (clazz == null) {
            if (type instanceof Class<?>) {
                clazz = (Class<?>) type;
            } else if (type instanceof ParameterizedType) {
                Type rawType = ((ParameterizedType) type).getRawType();
                if (rawType instanceof Class<?>) {
                    clazz = (Class<?>) rawType;
                }
            }
        }

        JsonObject schema = new JsonObject();
        if (clazz == null) {
            schema.addProperty("type", "object");
            return schema;
        }

        if (clazz.isArray()) {
            schema.addProperty("type", "array");
            schema.add("items", describeValue(clazz.getComponentType()));
            return schema;
        }

        if (clazz == boolean.class || clazz == Boolean.class) {
            schema.addProperty("type", "boolean");
            return schema;
        }
        if (Number.class.isAssignableFrom(clazz)
            || clazz.isPrimitive() && clazz != boolean.class && clazz != char.class) {
            schema.addProperty("type", clazz == float.class
                || clazz == double.class
                || clazz == Float.class
                || clazz == Double.class
                ? "number"
                : "integer");
            return schema;
        }
        if (clazz == String.class || clazz.isEnum() || clazz == Character.class || clazz == char.class) {
            schema.addProperty("type", "string");
            if (clazz.isEnum()) {
                JsonArray values = new JsonArray();
                Object[] constants = clazz.getEnumConstants();
                if (constants != null) {
                    for (Object constant : constants) {
                        values.add(new JsonPrimitive(String.valueOf(constant)));
                    }
                }
                schema.add("enum", values);
            }
            return schema;
        }

        schema.addProperty("type", "object");
        JsonObject properties = new JsonObject();
        for (Field field : clazz.getFields()) {
            if ((field.getModifiers() & java.lang.reflect.Modifier.STATIC) != 0) {
                continue;
            }
            properties.add(field.getName(), describeValue(field.getGenericType()));
        }
        schema.add("properties", properties);
        return schema;
    }

    private static com.google.gson.JsonElement describeValue(Type type) {
        if (type == null) {
            return JsonNull.INSTANCE;
        }
        if (type instanceof Class<?>) {
            return describeType(type, (Class<?>) type);
        }
        return describeType(type, null);
    }

    @SuppressWarnings("unused")
    private static Object copyArray(Object source) {
        int length = Array.getLength(source);
        Object copy = Array.newInstance(source.getClass().getComponentType(), length);
        System.arraycopy(source, 0, copy, 0, length);
        return copy;
    }

    private static void ensureParent(File file) throws IOException {
        File parent = file.getParentFile();
        if (parent != null) {
            Files.createDirectories(parent.toPath());
        }
    }
}
