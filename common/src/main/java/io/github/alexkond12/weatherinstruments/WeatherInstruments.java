package io.github.alexkond12.weatherinstruments;

import io.github.alexkond12.weatherinstruments.config.WIConfig;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

/**
 * Shared constants and the common entry point of the Weather Instruments mod.
 *
 * <p>Everything in the {@code common} project is loader-independent. Each loader project
 * (fabric / neoforge / forge) registers the content and calls {@link #init()}.</p>
 */
public final class WeatherInstruments {
    public static final String MOD_ID = "weatherinstruments";
    public static final String MOD_NAME = "Weather Instruments";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private WeatherInstruments() {
    }

    /**
     * Called once by every loader's entry point.
     *
     * @param loader    name of the loader, only used for the log message
     * @param configDir the game's config folder
     */
    public static void init(String loader, Path configDir) {
        WIConfig.load(configDir);
        LOGGER.info("{} loaded ({})", MOD_NAME, loader);
    }

    /** Creates an identifier in the mod's namespace, e.g. {@code weatherinstruments:barometer}. */
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
