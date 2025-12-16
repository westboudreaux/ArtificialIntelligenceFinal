public class AntColonyAdaptiveEvap extends AntColony {

    private final double minRho = 0.05;  // slowest evaporation
    private final double maxRho = 0.8;   // fastest evaporation for stagnation
    public double currentRho;             // dynamic evaporation
    private Double lastBest;
    private int stagnationCounter = 0;

    public AntColonyAdaptiveEvap(Graph graph, int numAnts, int iterations, long seed) {
        super(graph, numAnts, iterations, seed);
        this.currentRho = rho;  // start with default evaporation
        this.lastBest = Double.MAX_VALUE;
    }

    @Override
    public void evaporatePheromone() {
        // Adjust evaporation based on improvement
        if (bestLength < lastBest) {
            stagnationCounter = 0;
            currentRho = Math.max(minRho, currentRho * 0.8);  // slow decay -> exploit
            lastBest = bestLength;
        } else {
            stagnationCounter++;
            currentRho = Math.min(maxRho, currentRho * 1.2);  // fast decay -> explore
        }

        // Apply evaporation
        for (int i = 0; i < graph.n; i++) {
            for (int j = 0; j < graph.n; j++) {
                pheromone[i][j] *= (1.0 - currentRho);
            }
        }

        // Reset pheromones if stagnation persists
        if (stagnationCounter > 5) {
            for (int i = 0; i < graph.n; i++) {
                for (int j = 0; j < graph.n; j++) {
                    if (i != j) pheromone[i][j] = 1.0;
                }
            }
            stagnationCounter = 0;
            currentRho = rho;
        }

        // Aggressively reinforce best tour
        depositBestTourPheromone();
    }

    private void depositBestTourPheromone() {
        if (bestTour == null || bestLength <= 0) return;

        // stronger deposit than baseline
        double deposit = Q / bestLength * 2.0;

        for (int i = 0; i < graph.n - 1; i++) {
            int a = bestTour[i];
            int b = bestTour[i + 1];
            pheromone[a][b] += deposit;
            pheromone[b][a] += deposit;
        }

        int last = bestTour[graph.n - 1];
        int first = bestTour[0];
        pheromone[last][first] += deposit;
        pheromone[first][last] += deposit;
    }
}
