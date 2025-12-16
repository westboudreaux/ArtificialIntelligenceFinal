public class Graph {
    public final int n;
    private final double[][] dist;

    public Graph(double[][] dist) {
        this.n = dist.length;
        this.dist = dist;

    }

    public double distance(int i, int j) {
        return dist[i][j];
    }

    public double computeTourLength(int[] tour) {
        double length = 0;
        for (int i = 0; i < n - 1; i++)
            length += dist[tour[i]][tour[i + 1]];
        length += dist[tour[n - 1]][tour[0]];
        return length;

    }

}
