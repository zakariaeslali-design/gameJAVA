package org.example;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigLoader {

    private ConfigLoader() {
    }

    public static GameConfig load(Path path) {
        GameConfig config = read(path, GameConfig.class);
        return config != null ? config : new GameConfig();
    }

    public static WavesConfig loadWaves(Path path) {
        WavesConfig waves = read(path, WavesConfig.class);
        return waves != null ? waves : new WavesConfig();
    }

    private static <T> T read(Path path, Class<T> type) {
        try (Reader reader = Files.newBufferedReader(path)) {
            return new Gson().fromJson(reader, type);
        } catch (IOException | JsonSyntaxException e) {
            return null;
        }
    }
}