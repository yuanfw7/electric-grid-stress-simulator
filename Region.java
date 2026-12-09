import java.util.Random;

/**
 * Represents a region (city or area) that consumes electricity.
 * The demand is a simple time-of-day model with a sinusoidal peak
 * plus a bit of random noise.
 */
public class Region {
    private final String name;
    private final double baseDemand;     // base demand in MW
    private final double peakFactor;     // relative peak size (0.0 - 1.0)
    private final double noiseAmplitude; // max noise in MW
    private final Random rng;

    /**
     * Constructs a Region.
     *
     * @param name           region name
     * @param baseDemand     average/base demand in MW
     * @param peakFactor     multiplier for daily peak (0.3 means +30% at peak)
     * @param noiseAmplitude magnitude of random noise in MW
     */
    public Region(String name, double baseDemand, double peakFactor, double noiseAmplitude) {
        this.name = name;
        this.baseDemand = baseDemand;
        this.peakFactor = peakFactor;
        this.noiseAmplitude = noiseAmplitude;
        this.rng = new Random();
    }

    /**
     * Returns the power demand of this region at a given time of day.
     *
     * @param tHours time in hours (can be any real number; we use t mod 24)
     * @return demand in MW
     */
    public double demandAtTime(double tHours) {
        double dayFraction = (tHours % 24.0) / 24.0; // in [0,1)

        // Simple daily shape: sin wave, peak in late afternoon (~16:00).
        double peakShift = 16.0 / 24.0;
        double angle = 2.0 * Math.PI * (dayFraction - peakShift);
        double dailyVariation = Math.sin(angle);

        if (dailyVariation < 0) {
            dailyVariation = 0; // no "negative peak" at night, just flat-ish
        }

        double demand = baseDemand * (1.0 + peakFactor * dailyVariation);

        // Add small random noise (between -noiseAmplitude and +noiseAmplitude)
        double noise = (rng.nextDouble() * 2.0 - 1.0) * noiseAmplitude;
        demand += noise;

        // Demand cannot go below zero
        if (demand < 0) {
            demand = 0;
        }
        return demand;
    }

    public String getName() {
        return name;
    }
}