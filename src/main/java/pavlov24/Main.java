package pavlov24;

import pavlov24.core.Maze;
import pavlov24.core.MazeGenerator;
import pavlov24.graph.BfsResult;
import pavlov24.graph.BreadthFirstSearch;
import pavlov24.graph.MazeGraphAdapter;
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
        MazePrinter.printWithPath(maze, mazeGraph.positionsForPath(result.path()));
    }
}
