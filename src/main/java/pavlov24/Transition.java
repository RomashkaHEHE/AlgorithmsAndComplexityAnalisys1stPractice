package pavlov24;

public record Transition(Position nextState, double reward, boolean terminal) {
}
