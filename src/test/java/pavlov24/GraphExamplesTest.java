package pavlov24;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GraphExamplesTest {
    @Test
    void everyDocumentedExampleCanBeConstructed() {
        for (int i = 1; i <= 11; i++) {
            Graph graph = GraphExamples.create(String.format("graph%03d", i));
            assertNotNull(graph, "graph example " + i);
            assertTrue(graph.vertexCount() > 0);
        }
    }

    @Test
    void factoryReturnsIndependentGraphsAndRejectsUnknownNames() {
        Graph first = GraphExamples.create("graph001");
        Graph second = GraphExamples.create("graph001");
        first.addEdge(0, 6, 99);

        assertFalse(second.containsEdge(0, 6));
        assertThrows(IllegalArgumentException.class, () -> GraphExamples.create("missing"));
    }
}
