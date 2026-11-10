package pavlov24;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KruskalTest {
    @Test
    void findsMinimumSpanningTreeForConnectedGraph() {
        MinimumSpanningForest result = Kruskal.minimumSpanningForest(
                GraphExamples.createEdgeList("graph007"));

        assertEquals(9, result.totalWeight());
        assertEquals(5, result.edges().size());
        assertEquals(1, result.componentCount());
        assertTrue(result.isSpanningTree());
    }

    @Test
    void returnsMinimumSpanningForestForDisconnectedGraph() {
        MinimumSpanningForest result = Kruskal.minimumSpanningForest(
                GraphExamples.createEdgeList("graph008"));

        assertEquals(10, result.totalWeight());
        assertEquals(4, result.edges().size());
        assertEquals(3, result.componentCount());
        assertFalse(result.isSpanningTree());
    }

    @Test
    void handlesSingleVertexEmptyGraphLoopsAndParallelEdges() {
        MinimumSpanningForest singleton = Kruskal.minimumSpanningForest(
                new EdgeListGraph(1, false));
        assertTrue(singleton.isSpanningTree());
        assertEquals(0, singleton.totalWeight());
        assertTrue(singleton.edges().isEmpty());

        MinimumSpanningForest empty = Kruskal.minimumSpanningForest(
                new EdgeListGraph(0, false));
        assertEquals(0, empty.componentCount());
        assertFalse(empty.isSpanningTree());

        EdgeGraph graph = new EdgeListGraph(2, false);
        graph.addEdge(0, 0, -100);
        graph.addEdge(0, 1, 5);
        graph.addEdge(0, 1, -2);
        MinimumSpanningForest parallel = Kruskal.minimumSpanningForest(graph);
        assertEquals(-2, parallel.totalWeight());
        assertEquals(1, parallel.edges().size());
    }

    @Test
    void rejectsDirectedGraphsAndDetectsWeightOverflow() {
        assertThrows(IllegalArgumentException.class, () -> Kruskal.minimumSpanningForest(
                new EdgeListGraph(2, true)));

        EdgeGraph graph = new EdgeListGraph(3, false);
        graph.addEdge(0, 1, Long.MAX_VALUE);
        graph.addEdge(1, 2, 1);
        assertThrows(ArithmeticException.class, () -> Kruskal.minimumSpanningForest(graph));
    }
}
