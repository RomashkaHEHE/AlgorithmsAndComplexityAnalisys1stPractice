package pavlov24;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DijkstraTest {
    @Test
    void findsShortestRoutesAndIgnoresStaleHeapEntries() {
        Graph graph = GraphExamples.create("graph005");
        DijkstraResult result = Dijkstra.search(graph, 0);

        assertArrayEquals(new long[]{0, 4, 3, 5, 8}, result.distances());
        assertEquals(List.of(0, 2, 1, 4), result.pathTo(4));
    }

    @Test
    void supportsZeroWeightsAndParallelEdges() {
        Graph graph = new AdjacencyListGraph(3, true);
        graph.addEdge(0, 1, 8);
        graph.addEdge(0, 1, 0);
        graph.addEdge(1, 2, 0);

        DijkstraResult result = Dijkstra.search(graph, 0);
        assertArrayEquals(new long[]{0, 0, 0}, result.distances());
        assertEquals(List.of(0, 1, 2), result.pathTo(2));
    }

    @Test
    void reportsUnreachableVerticesAndSourcePath() {
        DijkstraResult result = Dijkstra.search(GraphExamples.create("graph006"), 0);
        assertEquals(9, result.distanceTo(3));
        assertFalse(result.isReachable(4));
        assertEquals(List.of(), result.pathTo(5));
        assertEquals(List.of(0), result.pathTo(0));
        assertEquals(DijkstraResult.UNREACHABLE, result.distanceTo(5));
    }

    @Test
    void rejectsNegativeWeightsEverywhereAndRejectsPathOverflow() {
        Graph negativeDisconnectedEdge = new AdjacencyListGraph(3, true);
        negativeDisconnectedEdge.addEdge(1, 2, -1);
        assertThrows(IllegalArgumentException.class,
                () -> Dijkstra.search(negativeDisconnectedEdge, 0));

        Graph overflow = new AdjacencyListGraph(3, true);
        overflow.addEdge(0, 1, Long.MAX_VALUE - 1);
        overflow.addEdge(1, 2, 2);
        assertThrows(ArithmeticException.class, () -> Dijkstra.search(overflow, 0));
    }

    @Test
    void rejectsInvalidSource() {
        Graph graph = new AdjacencyListGraph(1, false);
        assertThrows(IndexOutOfBoundsException.class, () -> Dijkstra.search(graph, 1));
    }
}
