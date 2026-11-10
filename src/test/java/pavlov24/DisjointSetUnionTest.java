package pavlov24;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DisjointSetUnionTest {
    @Test
    void joinsComponentsAndDoesNotDecrementCountForRedundantUnion() {
        DisjointSetUnion dsu = new DisjointSetUnion(5);
        assertEquals(5, dsu.componentCount());
        assertTrue(dsu.union(0, 1));
        assertTrue(dsu.union(1, 2));
        assertFalse(dsu.union(0, 2));
        assertTrue(dsu.connected(0, 2));
        assertFalse(dsu.connected(0, 3));
        assertEquals(3, dsu.componentCount());
    }

    @Test
    void supportsEmptySetAndChecksIndices() {
        DisjointSetUnion empty = new DisjointSetUnion(0);
        assertEquals(0, empty.componentCount());
        assertThrows(IndexOutOfBoundsException.class, () -> empty.find(0));
        assertThrows(IllegalArgumentException.class, () -> new DisjointSetUnion(-1));
    }
}
