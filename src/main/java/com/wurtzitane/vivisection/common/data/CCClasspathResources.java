package com.wurtzitane.vivisection.common.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.wurtzitane.vivisection.Vivisection;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public final class CCClasspathResources {

    private static final Gson GSON = new GsonBuilder().create();

    private CCClasspathResources() {
    }

    public static <T> T readJson(String resourcePath, Class<T> type) throws IOException {
        InputStream stream = Vivisection.class.getClassLoader().getResourceAsStream(resourcePath);
        if (stream == null) {
            throw new IOException("Missing classpath resource " + resourcePath);
        }
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, type);
        } catch (JsonParseException exception) {
            throw new IOException("Failed to parse " + resourcePath, exception);
        }
    }

    public static <T> T readJson(Path file, Class<T> type) throws IOException {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, type);
        } catch (JsonParseException exception) {
            throw new IOException("Failed to parse " + file, exception);
        }
    }
}
