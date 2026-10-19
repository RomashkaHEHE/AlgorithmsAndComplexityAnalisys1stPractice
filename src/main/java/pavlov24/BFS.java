package pavlov24;

import java.util.Arrays;

public class BFS {

    public static int[] search(Graph graph, int start) {
        int v = graph.vertexCount();
        boolean[] visited = new boolean[v];
        int[] parent = new int[v];
        Arrays.fill(parent, -1);

        Queue queue = new Queue();
        queue.enqueue(start);
        visited[start] = true;
        while (!queue.isEmpty()) {
            int current = queue.dequeue();
            graph.forEachOutgoing(
                    current,
                    (to, weight) -> {
                        if (!visited[to]) {
                            visited[to] = true;
                            parent[to] = current;
                            queue.enqueue(to);
                        }
                    }
            );
        }

        return parent;
    }

}
