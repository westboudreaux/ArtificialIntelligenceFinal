import java.util.Random;

public class AntTwoOpt extends Ant {
    public AntTwoOpt(Graph graph, double[][] pheromone, double alpha, double beta, Random rand) {
        super(graph, pheromone, alpha, beta, rand);
    }


    public void twoOptImprove() {
        boolean improved = true;
        int n = graph.n;
        int maxPasses = 50; // maximum number of improvement passes to avoid infinite loops
        int pass = 0;
        double epsilon = 1e-6; // small threshold to avoid floating-point oscillation

        while (improved && pass < maxPasses) {
            improved = false;
            pass++;

            outerLoop:
            for (int i = 0; i < graph.n - 1; i++) {
                for (int j = i + 1; j < graph.n; j++) {
                    int a = tour[i];
                    int b = tour[(i + 1) % graph.n];
                    int c = tour[j];
                    int d = tour[(j + 1) % graph.n];

                    double delta = -graph.distance(a, b) - graph.distance(c, d)
                            + graph.distance(a, c) + graph.distance(b, d);

                    if (delta < -epsilon) { // only consider meaningful improvements
                        reverseSegment(i + 1, j);
                        improved = true;
                        break outerLoop; // restart the outer while loop after a change
                    }
                }
            }
        }

        // update the tour length
        computeTourLength();

    }



    private void reverseSegment(int i, int j) {
        while (i < j) {
            int tmp = tour[i];
            tour[i] = tour[j];
            tour[j] = tmp;
            i++;
            j--;
        }
    }
}
