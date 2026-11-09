package pavlov24.graph;

/** Путь в виде номеров вершин и число извлечённых из очереди вершин. */
public record BfsResult(int[] path, int visitedVertices) {
    public BfsResult {
        path = path.clone();
    }

    @Override
    public int[] path() { return path.clone(); }

    /** Возвращает true, если BFS нашёл путь до цели. */
    public boolean found() { return path.length > 0; }

    /** Число рёбер в пути; для недостижимой цели возвращает -1. */
    public int pathLength() { return found() ? path.length - 1 : -1; }
}
