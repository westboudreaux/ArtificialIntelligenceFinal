public class AntColonyTwoOpt extends AntColony {
    public AntColonyTwoOpt(Graph graph, int numAnts, int iterations, long seed) {
        super(graph, numAnts, iterations, seed);
    }

    public void depositPheromone(AntTwoOpt[] ants) {
        for (AntTwoOpt ant : ants) {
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
