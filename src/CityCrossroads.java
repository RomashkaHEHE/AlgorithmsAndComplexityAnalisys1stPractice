import java.util.Scanner;

public class CityCrossroads {
    static boolean[] reachable(Graph graph, int start) {
        boolean[] visited = new boolean[graph.n];
        int[] queue = new int[graph.n];
        int front = 0;
        int back = 0;
        queue[back++] = start;
        visited[start] = true;
        while (front < back) {
            int v = queue[front++];
            for (int e = graph.head[v]; e != -1; e = graph.next[e]) {
                int u = graph.to[e];
                if (!visited[u]) {
                    visited[u] = true;
                    queue[back++] = u;
                }
            }
        }
        return visited;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        int m = in.nextInt();
        Graph graph = new Graph(n, 2 * m);
        for (int i = 0; i < m; i++) {
            int u = in.nextInt();
            int v = in.nextInt();
            graph.add(u, v, 1);
            graph.add(v, u, 1);
        }
        int k = in.nextInt();
        for (int i = 0; i < k; i++) {
            boolean[] visited = reachable(graph, in.nextInt());
            StringBuilder line = new StringBuilder();
            for (int v = 0; v < n; v++) {
                if (visited[v]) {
                    if (line.length() > 0) line.append(' ');
                    line.append(v);
                }
            }
            System.out.println(line);
        }
    }
}
