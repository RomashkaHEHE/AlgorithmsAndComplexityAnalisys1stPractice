package pavlov24;

import java.util.Scanner;

public class Delivery {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        int m = in.nextInt();
        int s = in.nextInt();
        AdjacencyListGraph graph = new AdjacencyListGraph(n, true);
        for (int i = 0; i < m; i++) {
            graph.addEdge(in.nextInt(), in.nextInt(), in.nextLong());
        }

        DijkstraResult result = Dijkstra.search(graph, s);
        int q = in.nextInt();
        for (int i = 0; i < q; i++) {
            int v = in.nextInt();
            long deadline = in.nextLong();
            boolean onTime = result.isReachable(v) && result.distanceTo(v) <= deadline;
            System.out.println(onTime ? "YES" : "NO");
        }
    }
}
