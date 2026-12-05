package org.example;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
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

    /**
     * Cherche d'abord le fichier sur le disque (a cote du jar ou dans le dossier courant),
     * puis dans les ressources embarquees dans le jar, et sinon utilise les valeurs par defaut.
     */
    private static <T> T read(Path path, Class<T> type) {
        T fromDisk = readFile(path, type);
        if (fromDisk != null) {
            return fromDisk;
        }
        return readResource(path.getFileName().toString(), type);
    }

    private static <T> T readFile(Path path, Class<T> type) {
        if (path == null || !Files.isReadable(path)) {
            return null;
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, type);
        } catch (IOException | JsonSyntaxException e) {
            return null;
        }
    }

    private static <T> T readResource(String name, Class<T> type) {
        try (InputStream in = ConfigLoader.class.getResourceAsStream("/" + name)) {
            if (in == null) {
                return null;
            }
            return new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), type);
        } catch (IOException | JsonSyntaxException e) {
            return null;
        }
    }
}
