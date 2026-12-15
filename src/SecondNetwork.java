import java.util.Arrays;
import java.util.Comparator;
import java.util.Scanner;

public class SecondNetwork {
    static class Edge {
        int u, v, id;
        long w;

        Edge(int u, int v, long w, int id) {
            this.u = u;
            this.v = v;
            this.w = w;
            this.id = id;
        }
    }

    static class Tree {
        long cost;
        boolean[] selected;
        int count;

        Tree(int m) {
            selected = new boolean[m];
        }
    }

    static int find(int[] parent, int v) {
        while (parent[v] != v) {
            parent[v] = parent[parent[v]];
            v = parent[v];
        }
        return v;
    }

    static Tree kruskal(int n, Edge[] sorted, int excluded) {
        int[] parent = new int[n];
        int[] size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        Tree tree = new Tree(sorted.length);
        for (Edge edge : sorted) {
            if (edge.id == excluded) continue;
            int a = find(parent, edge.u);
            int b = find(parent, edge.v);
            if (a == b) continue;
            if (size[a] < size[b]) {
                int temp = a;
                a = b;
                b = temp;
            }
            parent[b] = a;
            size[a] += size[b];
            tree.selected[edge.id] = true;
            tree.cost += edge.w;
            tree.count++;
        }
        return tree.count == n - 1 ? tree : null;
    }

    static long[] solve(int n, Edge[] edges, boolean strict) {
        Edge[] sorted = edges.clone();
        Arrays.sort(sorted, Comparator.comparingLong(edge -> edge.w));
        Tree first = kruskal(n, sorted, -1);
        if (first == null) return null;
        long second = Long.MAX_VALUE;
        if (!strict) {
            for (Edge edge : sorted) {
                if (first.selected[edge.id]) {
                    Tree candidate = kruskal(n, sorted, edge.id);
                    if (candidate != null) second = Math.min(second, candidate.cost);
                }
            }
        } else {
            Graph tree = new Graph(n, 2 * Math.max(0, n - 1));
            for (Edge edge : sorted) {
                if (first.selected[edge.id]) {
                    tree.add(edge.u, edge.v, edge.w);
                    tree.add(edge.v, edge.u, edge.w);
                }
            }
            for (Edge edge : sorted) {
                if (first.selected[edge.id] || edge.u == edge.v) continue;
                int[] parent = new int[n];
                long[] weight = new long[n];
                Arrays.fill(parent, -1);
                int[] queue = new int[n];
                int front = 0, back = 0;
                queue[back++] = edge.u;
                parent[edge.u] = edge.u;
                while (front < back && parent[edge.v] == -1) {
                    int v = queue[front++];
                    for (int e = tree.head[v]; e != -1; e = tree.next[e]) {
                        int u = tree.to[e];
                        if (parent[u] == -1) {
                            parent[u] = v;
                            weight[u] = tree.weight[e];
                            queue[back++] = u;
                        }
                    }
                }
                for (int v = edge.v; v != edge.u; v = parent[v]) {
                    long candidate = first.cost + edge.w - weight[v];
                    if (candidate > first.cost) second = Math.min(second, candidate);
                }
            }
        }
        return new long[]{first.cost, second};
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        int m = in.nextInt();
        Edge[] edges = new Edge[m];
        for (int i = 0; i < m; i++) {
            edges[i] = new Edge(in.nextInt(), in.nextInt(), in.nextLong(), i);
        }
        boolean strict = args.length == 0 || !args[0].equals("--different");
        long[] result = solve(n, edges, strict);
        if (result == null) {
            System.out.println("DISCONNECTED");
        } else {
            System.out.println("first=" + result[0] + " second="
                + (result[1] == Long.MAX_VALUE ? "NONE" : result[1]));
        }
    }
}
