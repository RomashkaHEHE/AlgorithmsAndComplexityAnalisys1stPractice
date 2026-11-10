package pavlov24;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BFSTest {
    @Test
    void findsUnweightedDistancesAndShortestPath() {
        Graph graph = new AdjacencyListGraph(6, false);
        graph.addEdge(0, 1, 100); // BFS не учитывает веса рёбер.
        graph.addEdge(0, 2, 1);
        graph.addEdge(2, 3, 1);
        graph.addEdge(1, 3, 1);
        graph.addEdge(3, 4, 1);

        BFSResult result = BFS.search(graph, 0);
        assertEquals(0, result.distanceTo(0));
        assertEquals(1, result.distanceTo(1));
        assertEquals(2, result.distanceTo(3));
        assertEquals(3, result.distanceTo(4));
        assertEquals(List.of(0, 2, 3, 4), result.pathTo(4));
        assertFalse(result.isReachable(5));
        assertEquals(List.of(), result.pathTo(5));
    }

    @Test
    void handlesSingleVertexAndRejectsInvalidSource() {
        Graph graph = new AdjacencyListGraph(1, true);
        BFSResult result = BFS.search(graph, 0);
        assertArrayEquals(new int[]{0}, result.distances());
        assertEquals(List.of(0), result.pathTo(0));
        assertThrows(IndexOutOfBoundsException.class, () -> BFS.search(graph, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> BFS.search(graph, 1));
        assertThrows(IllegalArgumentException.class, () -> BFS.search(null, 0));
    }

    @Test
    void handlesEmptyGraphByRejectingAnySource() {
        Graph graph = new AdjacencyListGraph(0, false);
        assertThrows(IndexOutOfBoundsException.class, () -> BFS.search(graph, 0));
    }
}
