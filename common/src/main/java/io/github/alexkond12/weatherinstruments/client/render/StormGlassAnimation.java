package io.github.alexkond12.weatherinstruments.client.render;

import io.github.alexkond12.weatherinstruments.weather.WeatherKind;

import java.util.Random;

/**
 * State of the crystals in one storm glass (SPEC.md 5.2, concept board {@code MODELS.stormglass}).
 * Plain Java without Minecraft classes; the random layout is seeded with the block position, so every
 * glass has its own but stable pattern. All sizes in pixels, angles in radians, time in seconds.
 */
public final class StormGlassAnimation {
    public static final int SETTLED = 7;
    public static final int SPECKS = 26;
    /** Fern bases: x, z, height; the first four grow up from the bottom, the others hang from the lid. */
    private static final float[][] FERNS = {
            {6.6F, 6.8F, 6.5F}, {9.3F, 7.2F, 5.2F}, {7.4F, 9.4F, 7.4F}, {9.0F, 9.2F, 4.4F},
            {7.0F, 7.6F, 3.6F}, {9.0F, 8.6F, 2.6F}, {7.8F, 9.4F, 3.0F}};
    public static final int FERN_COUNT = FERNS.length;
    public static final int UP_FERNS = 4;
    public static final float SEGMENT = 1.15F;
    private static final float SPECK_BOTTOM = 2.8F, SPECK_TOP = 13.4F, SPECK_FADE = 1.2F;

    /** Per weather: settled scale, speck visibility, upward fern growth, liquid opacity (SPEC.md 5.2 table). */
    private static final float[][] TARGETS = {
            {1.0F, 0.0F, 0.0F, 0.10F},   // clear
            {0.6F, 1.0F, 0.22F, 0.42F},  // rain
            {0.35F, 0.8F, 1.0F, 0.26F}}; // storm

    // Settled crystals on the bottom (y = 2.05).
    public final float[] settledX = new float[SETTLED], settledZ = new float[SETTLED], settledSize = new float[SETTLED];
    public final float[] settledHeight = new float[SETTLED], settledRot = new float[SETTLED], settledScale = new float[SETTLED];
    // Floating specks.
    public final float[] speckSize = new float[SPECKS], speckX = new float[SPECKS], speckY = new float[SPECKS], speckZ = new float[SPECKS];
    public final float[] speckRot = new float[SPECKS], speckScale = new float[SPECKS];
    private final float[] speckAngle = new float[SPECKS], speckRadius = new float[SPECKS], speckHeight = new float[SPECKS];
    private final float[] speckSpeed = new float[SPECKS], speckPhase = new float[SPECKS], speckVisible = new float[SPECKS];
    // Ferns.
    public final float[] fernX = new float[FERN_COUNT], fernZ = new float[FERN_COUNT], fernRot = new float[FERN_COUNT];
    public final int[] fernSegments = new int[FERN_COUNT];
    /** Growth 0..1 along the fern (scale Y); the width follows as min(1, 0.3 + growth). */
    public final float[] fernGrowth = new float[FERN_COUNT];
    public float liquidOpacity = 0.10F;

    private boolean started;
    private long lastNanos;

    public StormGlassAnimation(long seed) {
        Random random = new Random(seed);
        for (int i = 0; i < SETTLED; i++) {
            float s = 0.6F + random.nextFloat() * 0.7F;
            settledSize[i] = s;
            settledX[i] = 5.7F + s / 2 + random.nextFloat() * (4.6F - s);
            settledZ[i] = 5.7F + s / 2 + random.nextFloat() * (4.6F - s);
            settledHeight[i] = s * (0.6F + random.nextFloat() * 0.6F);
            settledRot[i] = random.nextFloat() * (float) Math.PI;
            settledScale[i] = 1.0F;
        }
        for (int i = 0; i < SPECKS; i++) {
            speckSize[i] = 0.28F + random.nextFloat() * 0.3F;
            speckAngle[i] = random.nextFloat() * (float) (Math.PI * 2);
            speckRadius[i] = 0.4F + random.nextFloat() * 2.1F;
            speckHeight[i] = SPECK_BOTTOM + random.nextFloat() * (SPECK_TOP - SPECK_BOTTOM);
            speckSpeed[i] = (0.4F + random.nextFloat() * 0.6F) * (random.nextBoolean() ? -1 : 1);
            speckPhase[i] = random.nextFloat() * 6.0F;
        }
        for (int i = 0; i < FERN_COUNT; i++) {
            fernX[i] = FERNS[i][0];
            fernZ[i] = FERNS[i][1];
            fernSegments[i] = Math.max(2, Math.round(FERNS[i][2] / SEGMENT));
            fernRot[i] = random.nextFloat() * (float) Math.PI;
        }
    }

    /**
     * Advances the animation.
     *
     * @param shown           the weather the glass shows
     * @param nowNanos        real time ({@link System#nanoTime()})
     * @param animate         false: jump to the final state without movement
     * @param speckMultiplier client option: share of the 26 specks that is drawn (0..2, capped at all)
     */
    public void update(WeatherKind shown, long nowNanos, boolean animate, float speckMultiplier) {
        float dt = started ? Math.min(0.25F, (nowNanos - lastNanos) / 1.0e9F) : 0.0F;
        lastNanos = nowNanos;
        double time = nowNanos / 1.0e9;
        float[] target = TARGETS[shown.ordinal()];
        boolean clear = shown == WeatherKind.CLEAR, storm = shown == WeatherKind.STORM;
        boolean jump = !animate || !started;
        started = true;
        float sp = jump ? 1.0F : Math.min(1.0F, dt * 0.9F);
        // Kept as a double: System.nanoTime() counts from boot, and after a few days of uptime a float
        // of seconds only changes in steps of a quarter second or more, which made the motion jerky.
        double t = time;
        int activeSpecks = Math.round(SPECKS * Math.max(0.0F, Math.min(1.0F, speckMultiplier)));

        for (int i = 0; i < SETTLED; i++) {
            float breathe = animate ? 0.93F + 0.07F * (float) Math.sin(t * 1.3F + i * 1.7F) : 1.0F;
            settledScale[i] += (target[0] * breathe - settledScale[i]) * sp;
        }

        float swirl = storm ? 1.6F : clear ? 0.35F : 0.8F;
        float rise = clear ? 0.35F : storm ? 0.0F : -0.25F;
        for (int i = 0; i < SPECKS; i++) {
            float visible = i >= activeSpecks ? 0.0F : clear ? (i < 5 ? 0.8F : 0.0F) : target[1];
            speckVisible[i] += (visible - speckVisible[i]) * sp;
            if (animate) {
                speckAngle[i] = wrap(speckAngle[i] + dt * speckSpeed[i] * swirl);
                speckHeight[i] += dt * (rise + (storm ? 0.25F * (float) Math.sin(t * 0.8F + speckPhase[i]) : 0.0F));
                if (speckHeight[i] > SPECK_TOP) {
                    speckHeight[i] = SPECK_BOTTOM;
                } else if (speckHeight[i] < SPECK_BOTTOM) {
                    speckHeight[i] = SPECK_TOP;
                }
                speckRot[i] = wrap(speckRot[i] + dt * speckSpeed[i]);
            }
            float edge = Math.max(0.0F, Math.min(1.0F, Math.min((speckHeight[i] - SPECK_BOTTOM) / SPECK_FADE, (SPECK_TOP - speckHeight[i]) / SPECK_FADE)));
            float wobble = animate ? (float) Math.sin(t * 1.7F + speckPhase[i]) * 0.25F : 0.0F;
            float pulse = animate ? 0.8F + 0.2F * (float) Math.sin(t * 3.0F + speckPhase[i]) : 1.0F;
            speckX[i] = 8.0F + (float) Math.cos(speckAngle[i]) * speckRadius[i];
            speckZ[i] = 8.0F + (float) Math.sin(speckAngle[i]) * speckRadius[i];
            speckY[i] = speckHeight[i] + wobble;
            speckScale[i] = speckVisible[i] * edge * pulse;
        }

        for (int i = 0; i < FERN_COUNT; i++) {
            float goal = i < UP_FERNS ? target[2] : (storm ? 1.0F : 0.0F);
            float current = fernGrowth[i];
            // Ferns grow slowly and dissolve faster.
            float rate = goal > current ? 0.35F : 0.8F;
            fernGrowth[i] = jump ? goal : current + (goal - current) * Math.min(1.0F, dt * rate);
        }
        liquidOpacity += (target[3] - liquidOpacity) * sp;
    }

    /** Keeps an angle in 0..2 pi, so that it never grows large enough to lose float precision. */
    private static float wrap(float angle) {
        float full = (float) (Math.PI * 2);
        return angle - full * (float) Math.floor(angle / full);
    }
}
