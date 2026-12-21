package pavlov24;

import java.util.ArrayList;
import java.util.Scanner;

public class SecondNetwork {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        int m = in.nextInt();
        EdgeListGraph graph = new EdgeListGraph(n, false);
        for (int i = 0; i < m; i++) {
            graph.addEdge(in.nextInt(), in.nextInt(), in.nextLong());
        }

        MinimumSpanningForest first = Kruskal.minimumSpanningForest(graph);
        if (!first.isSpanningTree()) {
            System.out.println("DISCONNECTED");
            return;
        }

        ArrayList<WeightedEdge> edges = new ArrayList<>();
        graph.forEachEdge(edges::add);
        Long second = null;
        for (WeightedEdge excluded : first.edges()) {
            EdgeListGraph other = new EdgeListGraph(n, false);
            for (WeightedEdge edge : edges) {
                if (edge != excluded) {
                    other.addEdge(edge.from(), edge.to(), edge.weight());
                }
            }
            MinimumSpanningForest candidate = Kruskal.minimumSpanningForest(other);
            if (candidate.isSpanningTree() && (second == null || candidate.totalWeight() < second)) {
                second = candidate.totalWeight();
            }
        }
        System.out.println("first=" + first.totalWeight() + " second=" + (second == null ? "NONE" : second));
    }
}
