package pavlov24;

import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class BinaryMinHeapTest {
    @Test
    void returnsValuesInPriorityOrderAndGrowsFromZeroCapacity() {
        BinaryMinHeap<Integer> heap = new BinaryMinHeap<>(Comparator.naturalOrder(), 0);
        int[] values = {7, 3, 9, 1, 5, 2, 2, 0, 12, 11};
        for (int value : values) heap.add(value);

        assertEquals(values.length, heap.size());
        int[] expected = {0, 1, 2, 2, 3, 5, 7, 9, 11, 12};
        for (int value : expected) assertEquals(value, heap.removeMin());
        assertTrue(heap.isEmpty());
    }

    @Test
    void supportsCustomPriorityAndReuseAfterRemovingAllValues() {
        BinaryMinHeap<String> heap = new BinaryMinHeap<>(Comparator.comparingInt(String::length));
        heap.add("longest");
        heap.add("xy");
        heap.add("one");

        assertEquals("xy", heap.removeMin());
        assertEquals("one", heap.removeMin());
        assertEquals("longest", heap.removeMin());
        heap.add("again");
        assertEquals("again", heap.removeMin());
    }

    @Test
    void rejectsInvalidArgumentsAndRemovingFromEmptyHeap() {
        assertThrows(IllegalArgumentException.class,
                () -> new BinaryMinHeap<Integer>(null));
        assertThrows(IllegalArgumentException.class,
                () -> new BinaryMinHeap<Integer>(Comparator.naturalOrder(), -1));
        BinaryMinHeap<Integer> heap = new BinaryMinHeap<>(Comparator.naturalOrder());
        assertThrows(IllegalArgumentException.class, () -> heap.add(null));
        assertThrows(NoSuchElementException.class, heap::removeMin);
    }
}
