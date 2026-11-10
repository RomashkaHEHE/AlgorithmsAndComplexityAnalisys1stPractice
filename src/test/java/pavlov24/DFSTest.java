package pavlov24;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DFSTest {
    @Test
    void visitsOnlyTheReachableComponentDespiteCycles() {
        Graph graph = new AdjacencyListGraph(5, false);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 0, 1);
        graph.addEdge(3, 4, 1);

        assertArrayEquals(new boolean[]{true, true, true, false, false}, DFS.search(graph, 0));
    }

    @Test
    void handlesIsolatedVertexAndInvalidSource() {
        Graph graph = new AdjacencyListGraph(2, true);
        assertArrayEquals(new boolean[]{false, true}, DFS.search(graph, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> DFS.search(graph, 2));
        assertThrows(IllegalArgumentException.class, () -> DFS.search(null, 0));
    }
}
