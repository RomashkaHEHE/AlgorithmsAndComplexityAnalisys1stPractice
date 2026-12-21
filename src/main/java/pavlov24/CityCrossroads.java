package pavlov24;

import java.util.Scanner;

public class CityCrossroads {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        int m = in.nextInt();
        AdjacencyListGraph graph = new AdjacencyListGraph(n, false);
        for (int i = 0; i < m; i++) {
            graph.addEdge(in.nextInt(), in.nextInt(), 1);
        }

        int k = in.nextInt();
        for (int i = 0; i < k; i++) {
            BFSResult result = BFS.search(graph, in.nextInt());
            StringBuilder line = new StringBuilder();
            for (int v = 0; v < n; v++) {
                if (result.isReachable(v)) {
                    if (line.length() > 0) line.append(' ');
                    line.append(v);
                }
            }
            System.out.println(line);
        }
    }
}
