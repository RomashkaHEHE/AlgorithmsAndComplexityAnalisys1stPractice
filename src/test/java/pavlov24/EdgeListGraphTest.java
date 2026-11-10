package pavlov24;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EdgeListGraphTest {
    @Test
    void storesEachInsertedUndirectedEdgeOnce() {
        EdgeListGraph graph = new EdgeListGraph(3, false);
        graph.addEdge(0, 1, 5);
        graph.addEdge(0, 1, 2);
        graph.addEdge(2, 2, 9);

        List<WeightedEdge> edges = new ArrayList<>();
        graph.forEachEdge(edges::add);
        assertEquals(List.of(
                new WeightedEdge(0, 1, 5),
                new WeightedEdge(0, 1, 2),
                new WeightedEdge(2, 2, 9)
        ), edges);
        assertTrue(graph.containsEdge(0, 1));
        assertTrue(graph.containsEdge(1, 0));
        int[] outgoing = new int[1];
        graph.forEachOutgoing(1, (to, weight) -> outgoing[0]++);
        assertEquals(2, outgoing[0]);
    }

    @Test
    void validatesVertexCountEndpointsAndConsumer() {
        assertThrows(IllegalArgumentException.class, () -> new EdgeListGraph(-1, false));
        EdgeListGraph graph = new EdgeListGraph(2, true);
        assertThrows(IndexOutOfBoundsException.class, () -> graph.addEdge(-1, 1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> graph.addEdge(0, 2, 0));
        assertThrows(IllegalArgumentException.class, () -> graph.forEachEdge(null));
        assertThrows(IllegalArgumentException.class, () -> graph.forEachOutgoing(0, null));
        assertThrows(IndexOutOfBoundsException.class, () -> graph.containsEdge(2, 0));
    }
}
