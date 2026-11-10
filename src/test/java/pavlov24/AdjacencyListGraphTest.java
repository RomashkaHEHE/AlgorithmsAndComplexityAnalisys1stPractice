package pavlov24;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdjacencyListGraphTest {
    @Test
    void undirectedEdgeIsVisibleFromBothEndsInAdjacencyLists() {
        AdjacencyListGraph graph = new AdjacencyListGraph(3, false);
        graph.addEdge(0, 1, 7);

        assertFalse(graph.isDirected());
        assertTrue(graph.containsEdge(0, 1));
        assertTrue(graph.containsEdge(1, 0));
        int[] outgoingFromZero = new int[1];
        int[] outgoingFromOne = new int[1];
        graph.forEachOutgoing(0, (to, weight) -> outgoingFromZero[0]++);
        graph.forEachOutgoing(1, (to, weight) -> outgoingFromOne[0]++);
        assertEquals(1, outgoingFromZero[0]);
        assertEquals(1, outgoingFromOne[0]);
    }

    @Test
    void directedEdgeHasOnlyOneDirection() {
        AdjacencyListGraph graph = new AdjacencyListGraph(2, true);
        graph.addEdge(0, 1, 2);

        assertTrue(graph.isDirected());
        assertTrue(graph.containsEdge(0, 1));
        assertFalse(graph.containsEdge(1, 0));
    }

    @Test
    void validatesSizeVerticesAndCallbacks() {
        assertThrows(IllegalArgumentException.class, () -> new AdjacencyListGraph(-1, false));
        AdjacencyListGraph graph = new AdjacencyListGraph(2, false);
        assertThrows(IndexOutOfBoundsException.class, () -> graph.addEdge(-1, 1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> graph.addEdge(0, 2, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> graph.containsEdge(2, 0));
        assertThrows(IllegalArgumentException.class, () -> graph.forEachOutgoing(0, null));
    }

    @Test
    void allowsParallelEdgesAndSelfLoops() {
        AdjacencyListGraph graph = new AdjacencyListGraph(2, false);
        graph.addEdge(0, 0, 3);
        graph.addEdge(0, 1, 4);
        graph.addEdge(0, 1, 1);

        int[] outgoingFromZero = new int[1];
        int[] outgoingFromOne = new int[1];
        graph.forEachOutgoing(0, (to, weight) -> outgoingFromZero[0]++);
        graph.forEachOutgoing(1, (to, weight) -> outgoingFromOne[0]++);
        assertEquals(4, outgoingFromZero[0]); // петля и два параллельных ребра
        assertEquals(2, outgoingFromOne[0]);
        assertTrue(graph.containsEdge(0, 0));
        assertTrue(graph.containsEdge(1, 0));
    }
}
