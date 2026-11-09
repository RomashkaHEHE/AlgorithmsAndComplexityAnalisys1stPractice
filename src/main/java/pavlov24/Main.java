package pavlov24;

import pavlov24.core.Maze;
import pavlov24.core.MazeGenerator;
import pavlov24.graph.BfsResult;
import pavlov24.graph.BreadthFirstSearch;
import pavlov24.graph.MazeGraphAdapter;
import pavlov24.planning.ValueIteration;
import pavlov24.planning.ValueIterationResult;
import pavlov24.presentation.MazePrinter;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    public static void main(String[] args) {
        Maze maze = MazeGenerator.generate(10, 10, 777);
        MazeGraphAdapter mazeGraph = new MazeGraphAdapter(maze);
        int startId = mazeGraph.idOf(maze.start());
        int goalId = mazeGraph.idOf(maze.goal());
        BfsResult result = BreadthFirstSearch.findPath(mazeGraph.graph(), startId, goalId);

        System.out.println("Число вершин графа: " + mazeGraph.graph().vertexCount());
        if (!result.found()) {
            System.out.println("Путь до цели не найден.");
            return;
        }

        System.out.println("Длина кратчайшего пути: " + result.pathLength());
        System.out.println("Извлечено вершин: " + result.visitedVertices());
        System.out.println("Кратчайший путь, найденный BFS:");
        MazePrinter.printWithPath(maze, mazeGraph.positionsForPath(result.path()));

        ValueIteration valueIteration = new ValueIteration(maze, 0.95, 1e-6, 10_000);
        ValueIterationResult planning = valueIteration.solve((sweep, delta, values) -> {
            // Редкие снимки показывают, как оценки распространяются от цели.
            if (sweep == 1 || sweep % 25 == 0) {
                System.out.printf("Value Iteration sweep %d, delta = %.6f%n", sweep, delta);
                MazePrinter.printValues(maze, values);
            }
        });
        System.out.println("Value Iteration: проходов = " + planning.sweeps()
                + ", обновлений = " + planning.updates()
                + ", сходимость = " + planning.converged()
                + ", длина маршрута = " + planning.pathLength());
        if (planning.pathLength() >= 0) {
            System.out.println("Маршрут по политике Value Iteration:");
            MazePrinter.printWithPath(maze, planning.path());
        }
    }
}
