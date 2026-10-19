package pavlov24;

public interface Graph {

    int vertexCount();
    void addEdge(int from, int to, long weight);
    boolean containsEdge(int from, int to);
    void forEachOngoing(int from, EdgeConsumer consumer);

}
