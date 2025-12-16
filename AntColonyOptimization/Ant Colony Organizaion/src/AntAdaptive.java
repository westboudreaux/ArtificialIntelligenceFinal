import java.util.Random;

public class AntAdaptive extends Ant {

    public AntAdaptive(Graph graph, double[][] pheromone, double alpha, double beta, Random rand) {
        super(graph, pheromone, alpha, beta, rand);
    }

    @Override
    public void constructTour() {
        boolean[] visited = new boolean[graph.n];
        int start = rand.nextInt(graph.n);
        tour[0] = start;
        visited[start] = true;

        for (int step = 1; step < graph.n; step++) {
            int current = tour[step - 1];
            int next = selectNextCityAggressive(current, visited);
            tour[step] = next;
            visited[next] = true;
        }

        computeTourLength();
    }

    private int selectNextCityAggressive(int city, boolean[] visited) {
        double[] probs = new double[graph.n];
        double sum = 0.0;

        for (int j = 0; j < graph.n; j++) {
            if (!visited[j]) {
                // Aggressive pheromone bias: alpha squared
                double tau = Math.pow(pheromone[city][j], alpha * 2);
                double eta = Math.pow(1.0 / graph.distance(city, j), beta);
                probs[j] = tau * eta + 1e-4 * rand.nextDouble(); // tiny stochastic factor
                sum += probs[j];
            }
        }

        double r = rand.nextDouble() * sum;
        double cumulative = 0.0;
        for (int j = 0; j < graph.n; j++) {
            if (!visited[j]) {
                cumulative += probs[j];
                if (cumulative >= r) return j;
            }
        }

        // fallback
        for (int j = 0; j < graph.n; j++)
            if (!visited[j]) return j;
        return -1; // should never happen
    }
}
