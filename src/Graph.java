import java.util.Arrays;

public class Graph {
    final int n;
    final int[] head;
    final int[] to;
    final int[] next;
    final long[] weight;
    int size;

    Graph(int n, int edgeCapacity) {
        this.n = n;
        head = new int[n];
        Arrays.fill(head, -1);
        to = new int[edgeCapacity];
        next = new int[edgeCapacity];
        weight = new long[edgeCapacity];
    }

    void add(int from, int target, long w) {
        to[size] = target;
        weight[size] = w;
        next[size] = head[from];
        head[from] = size++;
    }
}
