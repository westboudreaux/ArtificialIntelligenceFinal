import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;




class TSPResult {
    double length;
    int[] tour;

    TSPResult(double length, int[] tour) {
        this.length = length;
        this.tour = tour;
    }
}


public class Main {
    public static void main(String[] args) {
        int nCities = 20;
        int iterations = 500;
        int numAnts = 20;

        double[][] dist = new double[nCities][nCities];
        long seed = System.currentTimeMillis() % 100000;
        Random r = new Random(seed);
        long start = r.nextLong();

        // Generate random TSP distances
        for (int i = 0; i < nCities; i++) {
            for (int j = 0; j < nCities; j++) {
                dist[i][j] = (i == j) ? 0 : 1 + r.nextInt(100);
            }
        }

        Graph graph = new Graph(dist);
        // Create the optimal path for current seed ONE time
        TSPResult optimal = heldKarpWithPath(dist);


        // Initialize colonies
        AntColony baseline = new AntColony(graph, numAnts, iterations, start);
        AntColonyTwoOpt twoOpt = new AntColonyTwoOpt(graph, numAnts, iterations, start);
        AntColonyAdaptiveEvap adaptive = new AntColonyAdaptiveEvap(graph, numAnts, iterations, start);


        File outputDir = new File("output");
        if (!outputDir.exists()) outputDir.mkdirs();

        try (PrintWriter out = new PrintWriter(new File(outputDir, "results.csv"))) {
            // Header
            out.println("=== Ant Colony Optimization Results ===");
            out.println("Number of cities: " + nCities);
            out.println("Number of ants per colony: " + numAnts);
            out.println("Iterations: " + iterations);
            out.println("Seed: " + seed);
            out.println();

            // Column headers
            out.printf("Iteration -- Baseline Best Length -- TwoOpt Best Length -- Adaptive Best Length%n");

            for (int iter = 0; iter < iterations; iter++) {
                // Generate same starting tours for all colonies
                int[][] startingTours = new int[numAnts][graph.n];
                for (int k = 0; k < numAnts; k++) {
                    Ant temp = new Ant(graph, baseline.pheromone, baseline.alpha, baseline.beta, baseline.rand);
                    temp.constructTour();
                    startingTours[k] = temp.tour.clone();
                }

                baselineStep(baseline, startingTours);
                twoOptStep(twoOpt, startingTours, iter != 0);
                adaptiveStep(adaptive, startingTours, iter != 0);

                // Write CSV
                out.printf("%s,%s,%s,%s%n",
                        "Iteration: " + iter,
                        "  Base: " + String.format("%.5s", baseline.bestLength),
                        "  2-opt: " + String.format("%.5s", twoOpt.bestLength),
                        "  Adaptive: " + String.format("%.5s", adaptive.bestLength));




                out.flush();
            }

            // Final results
            out.println();
            out.println("=== Final Results ===");
            printFinalTour(out, "Baseline", baseline);
            printFinalTour(out, "2-Opt", twoOpt);
            printFinalTour(out, "Adaptive", adaptive);


            // Optimal Tour
            out.println();
            out.println("=== Optimal Solution (Held-Karp) ===");
            out.printf("Optimal Tour Length: %.5f%n", optimal.length);
            out.print("Optimal Tour: ");
            for (int i = 0; i < optimal.tour.length; i++) {
                out.print(optimal.tour[i]);
                if (i < optimal.tour.length - 1) {
                    out.print("->");
                }
            }
            out.println();


        } catch (FileNotFoundException e) {
            System.err.println("Could not create CSV file: " + e.getMessage());
        }

        // Terminal output
        System.out.println("======+====== Results Summary =====+=====");
        System.out.print("Graph Size: " + nCities + "x" + nCities);
        System.out.println();
        System.out.print("Iterations: " + iterations);
        System.out.println();
        System.out.print("# of Ants: " + numAnts);
        System.out.println();
        System.out.printf("Baseline Best Tour Length: %.3s%n", baseline.bestLength);
        System.out.print("Baseline Best Tour:  ");
        printTourComparison(baseline.bestTour, optimal.tour);
        System.out.printf("2-Opt Best Tour Length: %.3s%n", twoOpt.bestLength);
        System.out.print("2-Opt Best Tour:  ");
        printTourComparison(twoOpt.bestTour, optimal.tour);
        System.out.printf("Adaptive Best Tour Length: %.3s%n", adaptive.bestLength);
        System.out.print("Adaptive Best Tour:  ");
        printTourComparison(adaptive.bestTour, optimal.tour);
        System.out.println();
        System.out.println("=== Optimal Solution (Held-Karp) ===");
        System.out.printf("Optimal Tour Length: %.5f%n", optimal.length);
        System.out.print("Optimal Tour: ");
        for (int i = 0; i < optimal.tour.length; i++) {
            System.out.print(optimal.tour[i]);
            if (i < optimal.tour.length - 1) {
                System.out.print("->");
            }
        }

        System.out.println();

    }

    private static void baselineStep(AntColony colony, int[][] startingTours) {
        Ant[] ants = new Ant[colony.numAnts];
        for (int k = 0; k < colony.numAnts; k++) {
            ants[k] = new Ant(colony.graph, colony.pheromone, colony.alpha, colony.beta, colony.rand);
            System.arraycopy(startingTours[k], 0, ants[k].tour, 0, colony.graph.n);
            ants[k].computeTourLength();
            if (ants[k].tourLength < colony.bestLength) {
                colony.bestLength = ants[k].tourLength;
                colony.bestTour = ants[k].tour.clone();
            }
        }
        colony.evaporatePheromone();
        colony.depositPheromone(ants);
    }

    private static void twoOptStep(AntColonyTwoOpt colony, int[][] startingTours, Boolean apply) {
        AntTwoOpt[] ants = new AntTwoOpt[colony.numAnts];
        for (int k = 0; k < colony.numAnts; k++) {
            ants[k] = new AntTwoOpt(colony.graph, colony.pheromone, colony.alpha, colony.beta, colony.rand);
            System.arraycopy(startingTours[k], 0, ants[k].tour, 0, colony.graph.n);
            ants[k].computeTourLength();
            if (apply) ants[k].twoOptImprove();
            if (ants[k].tourLength < colony.bestLength) {
                colony.bestLength = ants[k].tourLength;
                colony.bestTour = ants[k].tour.clone();
            }
        }
        colony.evaporatePheromone();
        colony.depositPheromone(ants);
    }

    private static void adaptiveStep(AntColonyAdaptiveEvap colony, int[][] startingTours, Boolean apply) {
        AntAdaptive[] ants = new AntAdaptive[colony.numAnts];
        for (int k = 0; k < colony.numAnts; k++) {
            ants[k] = new AntAdaptive(colony.graph, colony.pheromone, colony.alpha, colony.beta, colony.rand);
            System.arraycopy(startingTours[k], 0, ants[k].tour, 0, colony.graph.n);
            ants[k].computeTourLength();
            if (apply) ants[k].constructTour();
            if (ants[k].tourLength < colony.bestLength) {
                colony.bestLength = ants[k].tourLength;
                colony.bestTour = ants[k].tour.clone();
            }
        }

        colony.evaporatePheromone();
        colony.depositPheromone(ants);

    }


    private static void printFinalTour(PrintWriter out, String label, AntColony colony) {
        out.println(label + " Best Tour Length: " + colony.bestLength);
        out.print(label + " Tour (cycle): ");

        int start = colony.bestTour[0];
        for (int city : colony.bestTour) {
            out.print(city + "->");
        }
        out.print(start); // close the cycle explicitly
        out.println();
    }


    // Create Optimal Path

    private static TSPResult heldKarpWithPath(double[][] dist) {
        int n = dist.length;
        int N = 1 << n;

        double[][] dp = new double[N][n];
        int[][] parent = new int[N][n];

        for (double[] row : dp)
            Arrays.fill(row, Double.POSITIVE_INFINITY);
        for (int[] row : parent)
            Arrays.fill(row, -1);

        // Start at city 0
        dp[1][0] = 0.0;

        for (int mask = 1; mask < N; mask++) {
            if ((mask & 1) == 0) continue; // must include city 0

            for (int j = 0; j < n; j++) {
                if ((mask & (1 << j)) == 0) continue;

                int prevMask = mask ^ (1 << j);
                if (prevMask == 0 && j == 0) continue;

                for (int k = 0; k < n; k++) {
                    if ((prevMask & (1 << k)) != 0) {
                        double newCost = dp[prevMask][k] + dist[k][j];
                        if (newCost < dp[mask][j]) {
                            dp[mask][j] = newCost;
                            parent[mask][j] = k;
                        }
                    }
                }
            }
        }

        // Find best final city (returning to 0)
        int fullMask = N - 1;
        double bestCost = Double.POSITIVE_INFINITY;
        int lastCity = -1;

        for (int j = 1; j < n; j++) {
            double cost = dp[fullMask][j] + dist[j][0];
            if (cost < bestCost) {
                bestCost = cost;
                lastCity = j;
            }
        }

        // Reconstruct path
        int[] tour = new int[n + 1];
        int mask = fullMask;
        int curr = lastCity;

        for (int i = n - 1; i >= 1; i--) {
            tour[i] = curr;
            int prev = parent[mask][curr];
            mask ^= (1 << curr);
            curr = prev;
        }

        tour[0] = 0;
        tour[n] = 0; // close the tour

        return new TSPResult(bestCost, tour);
    }

    public static void printTourComparison(int[] tour, int[] optimalTour) {
        int n = tour.length;
        final String GREEN = "\u001B[32m";
        final String RESET = "\u001B[0m";

        // Build a set of edges in the optimal tour for quick lookup
        Set<String> optimalEdges = new HashSet<>();
        for (int i = 0; i < n; i++) {
            int a = optimalTour[i];
            int b = optimalTour[(i + 1) % n]; // wrap around to form cycle
            optimalEdges.add(Math.min(a, b) + "-" + Math.max(a, b));
        }

        for (int i = 0; i < n; i++) {
            int a = tour[i];
            int b = tour[(i + 1) % n]; // wrap around

            String edgeKey = Math.min(a, b) + "-" + Math.max(a, b);

            System.out.print(a);
            if (i < n - 1) {
                if (optimalEdges.contains(edgeKey)) {
                    System.out.print(GREEN + "->" + RESET);
                } else {
                    System.out.print("->");
                }
            }
        }
        // Print last edge back to start
        int last = tour[n - 1];
        int first = tour[0];
        String edgeKey = Math.min(last, first) + "-" + Math.max(last, first);
        if (optimalEdges.contains(edgeKey)) {
            System.out.print(GREEN + "->" + RESET + first);
        } else {
            System.out.print("->" + first);
        }
        System.out.println();
    }

}


