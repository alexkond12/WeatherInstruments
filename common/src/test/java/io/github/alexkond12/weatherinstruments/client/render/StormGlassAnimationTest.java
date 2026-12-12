package io.github.alexkond12.weatherinstruments.client.render;

import io.github.alexkond12.weatherinstruments.weather.WeatherKind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class StormGlassAnimationTest {
    private static final long FRAME = 16_666_667L;                    // 60 frames per second

    /** After 40 days of uptime (System.nanoTime() counts from boot) the specks still move smoothly. */
    @Test
    void smoothAfterLongUptime() {
        long start = 40L * 24 * 3600 * 1_000_000_000L;
        StormGlassAnimation animation = new StormGlassAnimation(42L);
        animation.update(WeatherKind.RAIN, start, true, 1.0F);
        float[] previous = animation.speckY.clone();
        float largest = 0.0F;
        for (int frame = 1; frame <= 600; frame++) {
            animation.update(WeatherKind.RAIN, start + frame * FRAME, true, 1.0F);
            for (int i = 0; i < StormGlassAnimation.SPECKS; i++) {
                float step = Math.abs(animation.speckY[i] - previous[i]);
                if (step < 5.0F) {                                     // not a speck wrapping to the other end
                    largest = Math.max(largest, step);
                }
            }
            previous = animation.speckY.clone();
        }
        assertTrue(largest < 0.03F, "a speck jumped " + largest + " px in one frame");
    }
}
