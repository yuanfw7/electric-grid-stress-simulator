/**
 * Entry point for the Electric Grid Strain Simulator.
 *
 * This class wires together a few Regions and PowerPlants,
 * creates a Grid, and runs a 24-hour simulation.
 */
public class GridMain {
    public static void main(String[] args) {
        // ODE parameters: tweak these to change how stress behaves.
        double a = 0.7;  // how quickly stress decays on its own
        double b = 0.07; // how sensitive stress is to imbalance

        Grid grid = new Grid(a, b);

        // Create some regions with different demand profiles (values are made-up).
        grid.addRegion(new Region("Downtown",        80.0, 0.8, 5.0));
        grid.addRegion(new Region("Suburbs",         60.0, 0.6, 4.0));
        grid.addRegion(new Region("Industrial Park", 70.0, 0.4, 6.0));

        // Create two power plants.
        grid.addPlant(new PowerPlant("Coal Plant", 150.0, 80));
        grid.addPlant(new PowerPlant("Gas Plant",  120, 60));


        double t = 0.0;
        double dt = 0.25;   // 15 minute time steps
        double endTime = 24.0; // simulate 24 hours

        System.out.println("=== Electric Grid Strain Simulator ===");
        System.out.println("Simulating 24 hours in 15-minute steps...\n");

        while (t <= endTime) {
            grid.step(t, dt);
            t += dt;
        }

        System.out.println("Simulation complete.");
    }
}
