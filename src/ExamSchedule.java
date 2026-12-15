import java.util.Arrays;
import java.util.Scanner;

public class ExamSchedule {
    static int[][] layers(Graph graph) {
        int[] degree = new int[graph.n];
        for (int v = 0; v < graph.n; v++) {
            for (int e = graph.head[v]; e != -1; e = graph.next[e]) degree[graph.to[e]]++;
        }
        int[] queue = new int[graph.n];
        int front = 0, back = 0;
        for (int v = 0; v < graph.n; v++) {
            if (degree[v] == 0) queue[back++] = v;
        }
        int[][] result = new int[graph.n][];
        int count = 0;
        while (front < back) {
            int end = back;
            result[count++] = Arrays.copyOfRange(queue, front, end);
            while (front < end) {
                int v = queue[front++];
                for (int e = graph.head[v]; e != -1; e = graph.next[e]) {
                    int u = graph.to[e];
                    if (--degree[u] == 0) queue[back++] = u;
                }
            }
        }
        return back == graph.n ? Arrays.copyOf(result, count) : null;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        int m = in.nextInt();
        Graph graph = new Graph(n, m);
        for (int i = 0; i < m; i++) graph.add(in.nextInt(), in.nextInt(), 1);
        int[][] result = layers(graph);
        if (result == null) {
            System.out.println("CYCLE");
            return;
        }
        StringBuilder line = new StringBuilder("layers:");
        for (int i = 0; i < result.length; i++) {
            if (i > 0) line.append(" |");
            for (int v : result[i]) line.append(' ').append(v);
        }
        System.out.println(line);
        if (args.length > 0 && args[0].equals("--counts")) {
            System.out.print("counts:");
            for (int[] layer : result) System.out.print(" " + layer.length);
            System.out.println();
        }
    }
}
