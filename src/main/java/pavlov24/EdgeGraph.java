package pavlov24;

import java.util.function.Consumer;

public interface EdgeGraph extends Graph {

    /** Обходит каждое добавленное ребро один раз (в том числе для неориентированного графа). */
    void forEachEdge(Consumer<WeightedEdge> consumer);

}
