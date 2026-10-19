package pavlov24;

@FunctionalInterface
public interface EdgeConsumer {

    void accept(int to, long weight);

}
