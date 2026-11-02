package io.github.alexkond12.weatherinstruments.weather;

/**
 * Wind at one place and moment.
 *
 * @param directionRad where the wind comes from: 0 = from the east (+X), growing counter-clockwise
 *                     seen from above, north is -Z (so pi/2 = from the north)
 * @param strength     0..1, including gusts
 */
public record Wind(float directionRad, float strength) {
    public static final Wind CALM = new Wind(0.0F, 0.0F);

    /** Compass bearing in degrees for people: 0 = north, 90 = east, clockwise. */
    public float bearingDegrees() {
        return bearingDegrees(directionRad);
    }

    public static float bearingDegrees(float directionRad) {
        double deg = (90.0 - Math.toDegrees(directionRad)) % 360.0;
        if (deg < 0) {
            deg += 360.0;
        }
        // Rounding to float can turn 359.99999 into 360.
        float result = (float) deg;
        return result >= 360.0F ? 0.0F : result;
    }

    /** The same direction with another strength (e.g. 0 when sheltered). */
    public Wind withStrength(float newStrength) {
        return new Wind(directionRad, newStrength);
    }
}
