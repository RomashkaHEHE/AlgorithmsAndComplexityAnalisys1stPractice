package pavlov24;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        //testDFS();
        Graph graph = new AdjacencyListGraph(5, false);
        graph.addEdge(0, 1, 5);
        graph.addEdge(0, 2, 5);
        graph.addEdge(1, 3, 5);
        graph.addEdge(2, 4, 5);

        int[] result = BFS.search(graph, 0);
        System.out.println(Arrays.toString(result));

    }

    private static void testDFS() {
        Graph graph = new AdjacencyListGraph(4, false);
        graph.addEdge(0, 2, 2);
        graph.addEdge(0, 1, 5);

        boolean[] result = DFS.search(graph, 0);
        System.out.println(Arrays.toString(result));
    }
}