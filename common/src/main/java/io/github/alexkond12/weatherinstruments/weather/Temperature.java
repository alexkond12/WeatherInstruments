package io.github.alexkond12.weatherinstruments.weather;

/** Thermometer reading (SPEC.md 4.3): biome temperature mapped to 0..1, a bit colder in rain. */
public final class Temperature {
    public static final float DEFAULT_RAIN_OFFSET = -0.08F;
    public static final float DEFAULT_STORM_OFFSET = -0.12F;

    /** Words for a reading; {@link #id()} is the last part of the translation key. */
    public enum Word {
        FREEZING("freezing"), COLD("cold"), COOL("cool"), MILD("mild"), WARM("warm"), HOT("hot");

        private final String id;

        Word(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }
    }

    private Temperature() {
    }

    /**
     * @param biomeTemperature vanilla biome temperature at the instrument (with the height correction)
     * @param weather          the weather falling on the instrument: pass {@link WeatherKind#CLEAR} if it is
     *                         sheltered or the biome gets no rain there
     * @param rainOffset       config {@code thermometer.rainOffset}
     * @param stormOffset      config {@code thermometer.stormOffset}
     * @return 0..1, where biome temperature -0.5 is 0 and 2.0 is 1
     */
    public static float normalize(float biomeTemperature, WeatherKind weather, float rainOffset, float stormOffset) {
        float norm = clamp01((biomeTemperature + 0.5F) / 2.5F);
        float offset = switch (weather) {
            case CLEAR -> 0.0F;
            case RAIN -> rainOffset;
            case STORM -> stormOffset;
        };
        return clamp01(norm + offset);
    }

    public static float normalize(float biomeTemperature, WeatherKind weather) {
        return normalize(biomeTemperature, weather, DEFAULT_RAIN_OFFSET, DEFAULT_STORM_OFFSET);
    }

    public static Word word(float t) {
        if (t < 0.15F) {
            return Word.FREEZING;
        } else if (t < 0.35F) {
            return Word.COLD;
        } else if (t < 0.5F) {
            return Word.COOL;
        } else if (t < 0.65F) {
            return Word.MILD;
        } else if (t < 0.8F) {
            return Word.WARM;
        }
        return Word.HOT;
    }

    private static float clamp01(float v) {
        return v < 0.0F ? 0.0F : Math.min(v, 1.0F);
    }
}
