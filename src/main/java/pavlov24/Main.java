package pavlov24;

import pavlov24.core.Maze;
import pavlov24.core.MazeGenerator;
import pavlov24.graph.MazeGraphAdapter;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    public static void main(String[] args) {
        Maze maze = MazeGenerator.generate(10, 10, 7777);
        MazeGraphAdapter mazeGraph = new MazeGraphAdapter(maze);
        for(String row : maze.toRows()) {
            for (char c: row.toCharArray()) {
                switch (c) {
                   case '#' -> System.out.print("\uD83D\uDFEB");
                   case 'S' -> System.out.print("\uD83D\uDD37");
                   case 'G' -> System.out.print("\uD83D\uDCCD");
                   case '.' -> System.out.print("⬜️");
                }
            }
            System.out.println();
        }

        int startId = mazeGraph.idOf(maze.start());
        System.out.println("Число вершин графа: " + mazeGraph.graph().vertexCount());
        System.out.println("Соседи старта:");
        mazeGraph.graph().forEachOutgoing(startId, (to, weight) ->
                System.out.println("  " + mazeGraph.positionOf(to) + ", вес = " + weight));

    }
}
