package net.bitbylogic.soundlogger.capture;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.bitbylogic.soundlogger.SoundLoggerClient;
import net.fabricmc.loader.api.FabricLoader;

public final class CaptureStore {

    private static final int MAX_CAPTURES = 50;
    private static final Gson GSON = new Gson();
    private static final Type LIST_TYPE = new TypeToken<List<Capture>>() {
    }.getType();

    private static final List<Capture> CAPTURES = new ArrayList<>();

    private CaptureStore() {
    }

    public static Path directory() {
        return FabricLoader.getInstance().getConfigDir().resolve("soundlogger");
    }

    public static List<Capture> all() {
        return CAPTURES;
    }

    public static void add(Capture capture) {
        CAPTURES.add(0, capture);

        while (CAPTURES.size() > MAX_CAPTURES) {
            CAPTURES.remove(CAPTURES.size() - 1);
        }

        save();
    }

    public static void remove(Capture capture) {
        CAPTURES.remove(capture);
        save();
    }

    public static void clear() {
        CAPTURES.clear();
        save();
    }

    public static void load() {
        Path file = directory().resolve("captures.json");

        if (!Files.exists(file)) {
            return;
        }

        try {
            List<Capture> loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), LIST_TYPE);

            if (loaded == null) {
                return;
            }

            CAPTURES.clear();
            CAPTURES.addAll(loaded);
        } catch (Exception exception) {
            SoundLoggerClient.LOGGER.warn("Could not read capture history, starting empty", exception);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(directory());
            Files.writeString(directory().resolve("captures.json"), GSON.toJson(CAPTURES, LIST_TYPE), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            SoundLoggerClient.LOGGER.warn("Could not save capture history", exception);
        }
    }

}
