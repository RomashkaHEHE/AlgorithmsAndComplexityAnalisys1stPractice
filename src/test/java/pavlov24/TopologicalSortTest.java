package pavlov24;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TopologicalSortTest {
    @Test
    void ordersAllVerticesAndRespectsEveryDependency() {
        Graph graph = GraphExamples.create("graph009");
        TopologicalSortResult result = TopologicalSort.sort(graph);

        assertTrue(result.acyclic());
        assertEquals(7, result.order().size());
        for (int from = 0; from < graph.vertexCount(); from++) {
            int source = from;
            graph.forEachOutgoing(from, (to, weight) ->
                    assertTrue(result.order().indexOf(source) < result.order().indexOf(to)));
        }
    }

    @Test
    void handlesMultipleSourcesIsolatedVerticesAndEmptyDag() {
        TopologicalSortResult result = TopologicalSort.sort(
                GraphExamples.create("graph010"));
        assertTrue(result.acyclic());
        assertEquals(8, result.order().size());
        assertTrue(result.order().indexOf(0) < result.order().indexOf(1));
        assertTrue(result.order().indexOf(2) < result.order().indexOf(4));

        TopologicalSortResult empty = TopologicalSort.sort(new AdjacencyListGraph(0, true));
        assertTrue(empty.acyclic());
        assertTrue(empty.order().isEmpty());
    }

    @Test
    void reportsCycleWithPartialOrderAndRejectsUndirectedGraphs() {
        TopologicalSortResult result = TopologicalSort.sort(
                GraphExamples.create("graph011"));
        assertFalse(result.acyclic());
        assertEquals(List.of(0), result.order());
        assertThrows(IllegalArgumentException.class,
                () -> TopologicalSort.sort(new AdjacencyListGraph(2, false)));
        assertThrows(IllegalArgumentException.class, () -> TopologicalSort.sort(null));
    }
}
