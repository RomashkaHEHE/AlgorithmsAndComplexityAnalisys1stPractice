package pavlov24;

import java.util.Arrays;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {
        Maze maze = MazeGenerator.generate(10, 10, 7777);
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

    }
}
