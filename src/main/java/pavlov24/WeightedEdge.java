package pavlov24;

/** Ребро в том виде, в котором оно было добавлено в граф. */
public record WeightedEdge(int from, int to, long weight) { }
