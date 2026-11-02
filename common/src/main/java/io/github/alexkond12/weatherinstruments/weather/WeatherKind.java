package io.github.alexkond12.weatherinstruments.weather;

/** The weather a player can see. A thunderstorm is only visible while it also rains. */
public enum WeatherKind {
    CLEAR("clear"),
    RAIN("rain"),
    STORM("storm");

    private final String id;

    WeatherKind(String id) {
        this.id = id;
    }

    /** Stable lower-case name, used in NBT and translation keys. */
    public String id() {
        return id;
    }

    /** The visible weather for the vanilla rain and thunder flags. */
    public static WeatherKind of(boolean raining, boolean thundering) {
        return raining ? (thundering ? STORM : RAIN) : CLEAR;
    }

    /** Parses {@link #id()}; unknown names give {@link #CLEAR}. */
    public static WeatherKind byId(String id) {
        for (WeatherKind kind : values()) {
            if (kind.id.equals(id)) {
                return kind;
            }
        }
        return CLEAR;
    }
}
