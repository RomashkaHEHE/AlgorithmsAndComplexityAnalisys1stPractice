import java.util.Arrays;
import java.util.Scanner;

public class Delivery {
    static long[] distances(Graph graph, int start) {
        long[] distance = new long[graph.n];
        Arrays.fill(distance, Long.MAX_VALUE);
        boolean[] used = new boolean[graph.n];
        distance[start] = 0;
        for (int step = 0; step < graph.n; step++) {
            int v = -1;
            for (int i = 0; i < graph.n; i++) {
                if (!used[i] && (v == -1 || distance[i] < distance[v])) v = i;
            }
            if (v == -1 || distance[v] == Long.MAX_VALUE) break;
            used[v] = true;
            for (int e = graph.head[v]; e != -1; e = graph.next[e]) {
                if (graph.weight[e] < 0) throw new IllegalArgumentException();
                int u = graph.to[e];
                if (distance[v] <= Long.MAX_VALUE - graph.weight[e]) {
                    long candidate = distance[v] + graph.weight[e];
                    if (candidate < distance[u]) distance[u] = candidate;
                }
            }
        }
        return distance;
    }

    static boolean onTime(long distance, long deadline) {
        return distance != Long.MAX_VALUE && distance <= deadline;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        int m = in.nextInt();
        int s = in.nextInt();
        boolean undirected = args.length > 0 && args[0].equals("--undirected");
        Graph graph = new Graph(n, undirected ? 2 * m : m);
        for (int i = 0; i < m; i++) {
            int u = in.nextInt();
            int v = in.nextInt();
            long w = in.nextLong();
            if (w < 0 || w == Long.MAX_VALUE) throw new IllegalArgumentException();
            graph.add(u, v, w);
            if (undirected) graph.add(v, u, w);
        }
        long[] distance = distances(graph, s);
        int q = in.nextInt();
        for (int i = 0; i < q; i++) {
            int v = in.nextInt();
            long deadline = in.nextLong();
            System.out.println(onTime(distance[v], deadline) ? "YES" : "NO");
        }
    }
}
