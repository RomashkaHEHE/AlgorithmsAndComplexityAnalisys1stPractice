import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        int[][] parcels = {{329, 457, 657, 839}, {21, 4, 105, 33}};
        System.out.println("1. RadixSort: O(d * (n + 10)), d <= 8; memory O(n + 10)");
        for (int[] a : parcels) {
            ParcelNumbers.sort(a);
            System.out.println(Arrays.toString(a));
        }

        int[][] levels = {{3, 0, 2, 3, 1}, {2, 2, 0, 3}};
        System.out.println("2. CountingSort: O(n + 4); memory O(n + 4)");
        for (int[] a : levels) {
            AccessLevels.User[] users = new AccessLevels.User[a.length];
            for (int i = 0; i < a.length; i++) {
                users[i] = new AccessLevels.User("u" + i, a[i]);
            }
            AccessLevels.sort(users);
            int[] result = new int[a.length];
            for (int i = 0; i < users.length; i++) {
                result[i] = users[i].level;
            }
            System.out.println(Arrays.toString(result));
            System.out.println(Arrays.toString(users));
        }

        double[][] coordinates = {{0.25, 0.10, 0.80, 0.45}, {0.77, 0.07, 0.70}};
        System.out.println("3. BucketSort: expected O(n) for uniform input, worst O(n^2); memory O(n)");
        for (double[] a : coordinates) {
            PixelCoordinates.Pixel[] pixels = new PixelCoordinates.Pixel[a.length];
            for (int i = 0; i < a.length; i++) {
                pixels[i] = new PixelCoordinates.Pixel("p" + i, a[i]);
            }
            PixelCoordinates.sort(pixels);
            double[] result = new double[a.length];
            for (int i = 0; i < pixels.length; i++) {
                result[i] = pixels[i].coordinate;
            }
            System.out.println(Arrays.toString(result));
        }
    }
}
