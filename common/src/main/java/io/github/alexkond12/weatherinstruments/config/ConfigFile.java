package io.github.alexkond12.weatherinstruments.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Reads and writes one JSON config file with Gson (bundled with Minecraft, no extra dependency).
 * Missing keys get their default values, out-of-range values are clamped with a warning, and the
 * file is written back so that it always lists every option.
 */
final class ConfigFile {
    static final Logger LOGGER = LoggerFactory.getLogger("Weather Instruments");
    static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private ConfigFile() {
    }

    /** Implemented by the config classes: clamps every value and reports what was changed. */
    interface Validated {
        void validate(Consumer<String> warn);
    }

    static <T extends Validated> T load(Path file, Class<T> type, Supplier<T> defaults) {
        T config = null;
        if (Files.isRegularFile(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                config = GSON.fromJson(reader, type);
            } catch (IOException | JsonParseException e) {
                LOGGER.warn("Could not read {}, using default values: {}", file, e.getMessage());
            }
        }
        if (config == null) {
            config = defaults.get();
        }
        config.validate(message -> LOGGER.warn("{}: {}", file.getFileName(), message));
        write(file, config);
        return config;
    }

    /** Writes the config as pretty JSON; a failure is only logged. */
    static void write(Path file, Object config) {
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Could not write {}: {}", file, e.getMessage());
        }
    }

    static <T> T copy(T config, Class<T> type) {
        return GSON.fromJson(GSON.toJson(config), type);
    }

    static int clamp(int value, int min, int max, String name, Consumer<String> warn) {
        if (value < min || value > max) {
            int fixed = Math.max(min, Math.min(max, value));
            warn.accept(name + " = " + value + " is outside " + min + ".." + max + ", using " + fixed);
            return fixed;
        }
        return value;
    }

    static float clamp(float value, float min, float max, String name, Consumer<String> warn) {
        if (!(value >= min && value <= max)) { // also catches NaN
            float fixed = Float.isNaN(value) ? min : Math.max(min, Math.min(max, value));
            warn.accept(name + " = " + value + " is outside " + min + ".." + max + ", using " + fixed);
            return fixed;
        }
        return value;
    }

    static <T> T orDefault(T value, Supplier<T> defaults) {
        return value != null ? value : defaults.get();
    }

    static <T> List<T> orEmpty(List<T> value) {
        return value != null ? value : List.of();
    }
}
