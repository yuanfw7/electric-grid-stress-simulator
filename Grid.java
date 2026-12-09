import java.util.ArrayList;
import java.util.List;

/**
 * Grid ties Regions and PowerPlants together and simulates
 * the "stress" on the grid using a simple ODE and Euler's method.
 *
 * ODE model:
 *   dx/dt = -a * x + b * (G - D)
 * where x is grid stress, G is total generation, D is total demand.
 */
public class Grid {
    private final List<Region> regions;
    private final List<PowerPlant> plants;

    // ODE state and parameters
    private double stress; // x(t)
    private final double a; // decay rate
    private final double b; // sensitivity to imbalance

    public Grid(double a, double b) {
        this.regions = new ArrayList<>();
        this.plants = new ArrayList<>();
        this.a = a;
        this.b = b;
        this.stress = 0.0;
    }

    public void addRegion(Region region) {
        regions.add(region);
    }

    public void addPlant(PowerPlant plant) {
        plants.add(plant);
    }

    /**
     * Performs one simulation step.
     *
     * @param tHours  current time in hours
     * @param dtHours time step in hours
     */
    public void step(double tHours, double dtHours) {
        double totalDemand = 0.0;
        for (Region r : regions) {
            totalDemand += r.demandAtTime(tHours);
        }

        double totalMaxOutput = 0.0;
        for (PowerPlant p : plants) {
            totalMaxOutput += p.getMaxOutput();
        }

        // Target total generation: try to meet demand, capped at totalMaxOutput
        // RANDOM net-positive / net-negative behavior
        // random value between -0.6 and +0.6 (i.e., -60% to +60%)
        double randomFactor = (Math.random() * 1.2) - 0.6;

        // Base generation tries to meet demand
        double baseGeneration = totalDemand;

        // Add randomness, but cap at max output
        double targetTotalGeneration = baseGeneration * (1.0 + randomFactor);

        // Make sure it doesn't exceed total capacity
        if (targetTotalGeneration > totalMaxOutput) {
            targetTotalGeneration = totalMaxOutput;
        }
        if (targetTotalGeneration < 0) {
            targetTotalGeneration = 0;
        }
        // Split target equally among plants for simplicity
        double perPlantTarget = targetTotalGeneration / plants.size();
        for (PowerPlant p : plants) {
            p.updateOutput(perPlantTarget, dtHours);
        }

        double totalGeneration = 0.0;
        for (PowerPlant p : plants) {
            totalGeneration += p.getCurrentOutput();
        }

        double imbalance = totalGeneration - totalDemand; // G - D

        // Euler update for stress: x_new = x_old + dt * (-a x + b (G - D))
        stress = stress + dtHours * (-a * stress + b * imbalance);

        double strain = 0.0;
        if (totalMaxOutput > 0) {
            strain = totalDemand / totalMaxOutput; // utilization ratio
        }

        printStatus(tHours, totalDemand, totalGeneration, strain, imbalance);
    }

    private void printStatus(double tHours, double totalDemand, double totalGeneration,
                             double strain, double imbalance) {
        System.out.printf(
            "Time: %5.2f h | Demand: %8.2f MW | Gen: %8.2f MW | " +
            "Strain: %4.2f | Stress: %8.4f | Imbalance: %10.4f%n",
            tHours, totalDemand, totalGeneration, strain, stress, imbalance
        );

        if (strain > 0.9 && strain <= 1.0) {
            System.out.println("  WARNING: Grid operating under high strain (>= 90% of capacity).");
        } else if (strain > 1.0) {
            System.out.println("  CRITICAL: Demand exceeds total generation capacity! Possible blackout.");
        }

        if (Math.abs(stress) > 5.0) {
            System.out.println("  NOTE: Stress magnitude is high. The grid has been imbalanced for a while.");
        }
        System.out.println();
    }
}
