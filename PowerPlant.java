/**
 * Represents a power plant that can generate electricity up to a maximum
 * capacity and can only change its output at a limited ramp rate.
 */
public class PowerPlant {
    private final String name;
    private final double maxOutput; // MW
    private final double rampRate;  // MW per hour
    private double currentOutput;   // MW

    /**
     * Constructs a PowerPlant.
     *
     * @param name       plant name
     * @param maxOutput  maximum output in MW
     * @param rampRate   how fast the plant can change its output (MW per hour)
     */
    public PowerPlant(String name, double maxOutput, double rampRate) {
        this.name = name;
        this.maxOutput = maxOutput;
        this.rampRate = rampRate;
        this.currentOutput = 0.0; // start offline
    }

    /**
     * Adjusts the current output toward a target, limited by the ramp rate.
     *
     * @param targetOutput desired output in MW
     * @param dtHours      time step in hours
     */
    public void updateOutput(double targetOutput, double dtHours) {
        if (targetOutput < 0) {
            targetOutput = 0;
        }
        if (targetOutput > maxOutput) {
            targetOutput = maxOutput;
        }

        double maxChange = rampRate * dtHours;
        double diff = targetOutput - currentOutput;

        if (Math.abs(diff) <= maxChange) {
            currentOutput = targetOutput;
        } else if (diff > 0) {
            currentOutput += maxChange;
        } else {
            currentOutput -= maxChange;
        }
    }

    public double getCurrentOutput() {
        return currentOutput;
    }

    public double getMaxOutput() {
        return maxOutput;
    }

    public String getName() {
        return name;
    }
}
