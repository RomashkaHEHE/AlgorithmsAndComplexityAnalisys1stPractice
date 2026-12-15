package pavlov24;

import pavlov24.core.Maze;
import pavlov24.core.MazeGenerator;
import pavlov24.graph.BfsResult;
import pavlov24.graph.BreadthFirstSearch;
import pavlov24.graph.MazeGraphAdapter;
import pavlov24.planning.QLearningAgent;
import pavlov24.planning.QLearningResult;
import pavlov24.planning.ValueIteration;
import pavlov24.planning.ValueIterationResult;

import java.util.Locale;

public class Comparison {
    public static void main(String[] args) {
        int[] seeds = {42, 123, 777, 2026, 31415};
        System.out.println("| Seed | BFS: путь | Извлечено вершин | VI: путь | Проходы VI | Обновления VI | Q: путь | Шаги обучения Q | Успехи Q | Доля |");
        System.out.println("|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|");
        for (int seed : seeds) {
            Maze maze = MazeGenerator.generate(10, 10, seed);
            MazeGraphAdapter graph = new MazeGraphAdapter(maze);
            BfsResult bfs = BreadthFirstSearch.findPath(graph.graph(),
                    graph.idOf(maze.start()), graph.idOf(maze.goal()));
            ValueIterationResult vi = new ValueIteration(maze, 0.95, 1e-6, 10000).solve();
            QLearningAgent agent = new QLearningAgent(maze, maze.states(), maze.start(),
                    0.5, 0.95, 1.0, 0.995, 0.05, 777L);
            QLearningResult q = agent.train(2000, 300);
            System.out.printf(Locale.ROOT, "| %d | %d | %d | %d | %d | %d | %d | %d | %d/%d | %.2f%% |%n",
                    seed, bfs.pathLength(), bfs.visitedVertices(), vi.pathLength(),
                    vi.sweeps(), vi.updates(), q.pathLength(), q.totalSteps(),
                    q.successfulEpisodes(), q.episodes(), 100.0 * q.successfulEpisodes() / q.episodes());
        }
    }
}
