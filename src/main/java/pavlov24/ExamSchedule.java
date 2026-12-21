package pavlov24;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.StringJoiner;

public class ExamSchedule {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        int m = in.nextInt();
        AdjacencyListGraph graph = new AdjacencyListGraph(n, true);
        for (int i = 0; i < m; i++) {
            graph.addEdge(in.nextInt(), in.nextInt(), 1);
        }

        TopologicalSortResult result = TopologicalSort.sort(graph);
        if (!result.acyclic()) {
            System.out.println("CYCLE");
            return;
        }

        int[] layer = new int[n];
        for (int v : result.order()) {
            graph.forEachOutgoing(v, (to, weight) -> {
                layer[to] = Math.max(layer[to], layer[v] + 1);
            });
        }

        ArrayList<StringJoiner> groups = new ArrayList<>();
        for (int v : result.order()) {
            if (layer[v] == groups.size()) groups.add(new StringJoiner(" "));
            groups.get(layer[v]).add(String.valueOf(v));
        }
        StringJoiner answer = new StringJoiner(" | ");
        for (StringJoiner group : groups) answer.add(group.toString());
        System.out.println("layers: " + answer);
    }
}
