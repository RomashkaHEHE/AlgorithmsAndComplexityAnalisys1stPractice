import java.util.Arrays;
import java.util.Random;

public class Tests {
    public static void main(String[] args) {
        Graph roads = new Graph(5, 6);
        roads.add(0, 1, 1);
        roads.add(1, 0, 1);
        roads.add(1, 2, 1);
        roads.add(2, 1, 1);
        roads.add(3, 3, 1);
        if (!Arrays.equals(CityCrossroads.reachable(roads, 0),
                new boolean[]{true, true, true, false, false})) throw new AssertionError();
        if (!CityCrossroads.reachable(roads, 4)[4]) throw new AssertionError();

        Graph delivery = new Graph(5, 5);
        delivery.add(0, 1, 4);
        delivery.add(0, 2, 2);
        delivery.add(2, 1, 1);
        delivery.add(1, 3, 0);
        delivery.add(0, 3, 10);
        long[] distance = Delivery.distances(delivery, 0);
        if (!Arrays.equals(distance, new long[]{0, 3, 2, 3, Long.MAX_VALUE})) throw new AssertionError();
        if (!Delivery.onTime(distance[3], 3) || Delivery.onTime(distance[3], 2)
                || Delivery.onTime(distance[4], Long.MAX_VALUE)) throw new AssertionError();
        Graph large = new Graph(3, 2);
        large.add(0, 1, 2_000_000_000L);
        large.add(1, 2, 2_000_000_000L);
        if (Delivery.distances(large, 0)[2] != 4_000_000_000L) throw new AssertionError();

        Graph exams = new Graph(6, 5);
        exams.add(0, 3, 1);
        exams.add(1, 3, 1);
        exams.add(2, 4, 1);
        exams.add(3, 5, 1);
        exams.add(4, 5, 1);
        if (!Arrays.deepEquals(ExamSchedule.layers(exams),
                new int[][]{{0, 1, 2}, {3, 4}, {5}})) throw new AssertionError();
        Graph cyclic = new Graph(3, 2);
        cyclic.add(0, 1, 1);
        cyclic.add(1, 0, 1);
        if (ExamSchedule.layers(cyclic) != null) throw new AssertionError();
        if (ExamSchedule.layers(new Graph(0, 0)).length != 0) throw new AssertionError();

        SecondNetwork.Edge[] example = {
            new SecondNetwork.Edge(0, 1, 1, 0), new SecondNetwork.Edge(0, 2, 2, 1),
            new SecondNetwork.Edge(0, 3, 5, 2), new SecondNetwork.Edge(1, 2, 2, 3),
            new SecondNetwork.Edge(1, 3, 4, 4), new SecondNetwork.Edge(2, 3, 3, 5)
        };
        if (!Arrays.equals(SecondNetwork.solve(4, example, false), new long[]{6, 6})) throw new AssertionError();
        if (!Arrays.equals(SecondNetwork.solve(4, example, true), new long[]{6, 7})) throw new AssertionError();
        checkTrees(4, example);
        checkTrees(2, new SecondNetwork.Edge[]{new SecondNetwork.Edge(0, 1, 2, 0)});
        checkTrees(3, new SecondNetwork.Edge[]{new SecondNetwork.Edge(0, 1, 2, 0)});
        checkTrees(2, new SecondNetwork.Edge[]{
            new SecondNetwork.Edge(0, 1, 2, 0), new SecondNetwork.Edge(0, 1, 2, 1),
            new SecondNetwork.Edge(0, 1, 3, 2), new SecondNetwork.Edge(0, 0, -5, 3)
        });
        Random random = new Random(42);
        for (int test = 0; test < 30; test++) {
            SecondNetwork.Edge[] edges = new SecondNetwork.Edge[7];
            for (int i = 0; i < edges.length; i++) {
                edges[i] = new SecondNetwork.Edge(random.nextInt(4), random.nextInt(4),
                    random.nextInt(7) - 2, i);
            }
            checkTrees(4, edges);
        }
        System.out.println("Tests passed");
    }

    private static void checkTrees(int n, SecondNetwork.Edge[] edges) {
        long minimum = Long.MAX_VALUE;
        long strictSecond = Long.MAX_VALUE;
        int minimumCount = 0;
        for (int mask = 0; mask < (1 << edges.length); mask++) {
            if (Integer.bitCount(mask) != n - 1) continue;
            int[] parent = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;
            long cost = 0;
            boolean tree = true;
            for (int i = 0; i < edges.length; i++) {
                if ((mask & (1 << i)) == 0) continue;
                SecondNetwork.Edge edge = edges[i];
                int a = SecondNetwork.find(parent, edge.u);
                int b = SecondNetwork.find(parent, edge.v);
                if (a == b) {
                    tree = false;
                    break;
                }
                parent[a] = b;
                cost += edge.w;
            }
            if (!tree) continue;
            if (cost < minimum) {
                strictSecond = minimum;
                minimum = cost;
                minimumCount = 1;
            } else if (cost == minimum) {
                minimumCount++;
            } else {
                strictSecond = Math.min(strictSecond, cost);
            }
        }
        long[] actual = SecondNetwork.solve(n, edges, false);
        long[] strict = SecondNetwork.solve(n, edges, true);
        if (minimum == Long.MAX_VALUE) {
            if (actual != null || strict != null) throw new AssertionError();
        } else {
            long alternative = minimumCount > 1 ? minimum : strictSecond;
            if (!Arrays.equals(actual, new long[]{minimum, alternative})
                    || !Arrays.equals(strict, new long[]{minimum, strictSecond})) throw new AssertionError();
        }
    }
}
