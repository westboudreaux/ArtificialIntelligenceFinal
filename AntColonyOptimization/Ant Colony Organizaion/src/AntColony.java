import java.util.Random;

public class AntColony {
    public final Graph graph;
    public final int numAnts;
    public final int iterations;
    public final Random rand;
    public final double alpha = 1.0;
    public final double beta = 5.0;
    public final double rho = 0.5; // evaporation
    public final double Q = 100.0; // pheromone deposit

    public double[][] pheromone;

    public double bestLength = Double.MAX_VALUE;
    public int[] bestTour;

    public AntColony(Graph graph, int numAnts, int iterations, long seed) {
        this.graph = graph;
        this.numAnts = numAnts;
        this.iterations = iterations;
        this.rand = new Random(seed);
        this.pheromone = new double[graph.n][graph.n];
        for (int i = 0; i < graph.n; i++)
            for (int j = 0; j < graph.n; j++)
                if (i != j) pheromone[i][j] = 1.0;
    }

    public void evaporatePheromone() {
        for (int i = 0; i < graph.n; i++)
            for (int j = 0; j < graph.n; j++)
                pheromone[i][j] *= (1.0 - rho);
    }

    public void depositPheromone(Ant[] ants) {
        for (Ant ant : ants) {
            double deposit = Q / ant.tourLength;
            for (int i = 0; i < graph.n - 1; i++) {
                int a = ant.tour[i];
                int b = ant.tour[i + 1];
                pheromone[a][b] += deposit;
                pheromone[b][a] += deposit;
            }
            int last = ant.tour[graph.n - 1];
            int first = ant.tour[0];
            pheromone[last][first] += deposit;
            pheromone[first][last] += deposit;
        }
    }
}
