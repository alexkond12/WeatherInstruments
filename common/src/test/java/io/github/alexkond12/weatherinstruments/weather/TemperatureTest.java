package io.github.alexkond12.weatherinstruments.weather;

import org.junit.jupiter.api.Test;

import static io.github.alexkond12.weatherinstruments.weather.Temperature.Word;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TemperatureTest {
    @Test
    void scaleBounds() {
        assertEquals(0.0F, Temperature.normalize(-0.5F, WeatherKind.CLEAR), 1e-6);
        assertEquals(1.0F, Temperature.normalize(2.0F, WeatherKind.CLEAR), 1e-6);
        assertEquals(0.0F, Temperature.normalize(-2.0F, WeatherKind.CLEAR), 1e-6);
        assertEquals(1.0F, Temperature.normalize(5.0F, WeatherKind.CLEAR), 1e-6);
        assertEquals(0.52F, Temperature.normalize(0.8F, WeatherKind.CLEAR), 1e-6); // plains
    }

    @Test
    void rainAndStormAreColder() {
        assertEquals(0.44F, Temperature.normalize(0.8F, WeatherKind.RAIN), 1e-6);
        assertEquals(0.40F, Temperature.normalize(0.8F, WeatherKind.STORM), 1e-6);
        assertEquals(0.0F, Temperature.normalize(-0.5F, WeatherKind.STORM), 1e-6);
        assertEquals(0.3F, Temperature.normalize(0.8F, WeatherKind.RAIN, -0.22F, -0.5F), 1e-6);
    }

    @Test
    void words() {
        assertEquals(Word.FREEZING, Temperature.word(0.0F));
        assertEquals(Word.FREEZING, Temperature.word(0.149F));
        assertEquals(Word.COLD, Temperature.word(0.15F));
        assertEquals(Word.COOL, Temperature.word(0.35F));
        assertEquals(Word.MILD, Temperature.word(0.5F));
        assertEquals(Word.WARM, Temperature.word(0.65F));
        assertEquals(Word.HOT, Temperature.word(0.8F));
        assertEquals(Word.HOT, Temperature.word(1.0F));
    }
}
