import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

public class Tests {
    public static void main(String[] args) {
        int[][] parcels = {
            {}, {0}, {329, 457, 657, 839}, {21, 4, 105, 33},
            {99_999_999, 0, 10_000_000, 1}, {12, 12, 0, 12}, {100, 10, 1, 0}
        };
        for (int[] a : parcels) {
            checkParcels(a);
        }
        checkLevels(new int[]{});
        checkLevels(new int[]{3, 0, 2, 3, 1});
        checkLevels(new int[]{2, 2, 0, 3});
        checkLevels(new int[]{1, 1, 1, 1});
        checkPixels(new double[]{});
        checkPixels(new double[]{0.25, 0.10, 0.80, 0.45});
        checkPixels(new double[]{0.77, 0.07, 0.70});
        checkPixels(new double[]{0.99, 0, Math.nextDown(1.0), 0.5, 0.5});
        checkPixels(new double[]{0.11, 0.12, 0.10, 0.11, 0.12});

        Random random = new Random(42);
        for (int test = 0; test < 20; test++) {
            int[] a = new int[100];
            int[] levels = new int[100];
            double[] pixels = new double[100];
            for (int i = 0; i < a.length; i++) {
                a[i] = random.nextInt(100_000_000);
                levels[i] = random.nextInt(4);
                pixels[i] = random.nextDouble();
            }
            checkParcels(a);
            checkLevels(levels);
            checkPixels(pixels);
        }
        expectInvalid(1);
        expectInvalid(2);
        expectInvalid(3);
        expectInvalid(4);
        expectInvalid(5);
        expectInvalid(6);
        System.out.println("Tests passed");
    }

    private static void checkParcels(int[] a) {
        int[] expected = a.clone();
        Arrays.sort(expected);
        int[] actual = a.clone();
        ParcelNumbers.sort(actual);
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError("Parcels");
        }
    }

    private static void checkLevels(int[] a) {
        AccessLevels.User[] actual = new AccessLevels.User[a.length];
        for (int i = 0; i < a.length; i++) {
            actual[i] = new AccessLevels.User("u" + i, a[i]);
        }
        AccessLevels.User[] expected = actual.clone();
        Arrays.sort(expected, Comparator.comparingInt(user -> user.level));
        AccessLevels.sort(actual);
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError("Access levels or stability");
        }
    }

    private static void checkPixels(double[] a) {
        PixelCoordinates.Pixel[] actual = new PixelCoordinates.Pixel[a.length];
        for (int i = 0; i < a.length; i++) {
            actual[i] = new PixelCoordinates.Pixel("p" + i, a[i]);
        }
        PixelCoordinates.Pixel[] expected = actual.clone();
        Arrays.sort(expected, Comparator.comparingDouble(pixel -> pixel.coordinate));
        PixelCoordinates.sort(actual);
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError("Pixel coordinates");
        }
    }

    private static void expectInvalid(int test) {
        try {
            switch (test) {
                case 1 -> ParcelNumbers.sort(new int[]{-1});
                case 2 -> ParcelNumbers.sort(new int[]{100_000_000});
                case 3 -> AccessLevels.sort(new AccessLevels.User[]{new AccessLevels.User("x", 4)});
                case 4 -> PixelCoordinates.sort(new PixelCoordinates.Pixel[]{new PixelCoordinates.Pixel("x", 1)});
                case 5 -> PixelCoordinates.sort(new PixelCoordinates.Pixel[]{new PixelCoordinates.Pixel("x", Double.NaN)});
                case 6 -> PixelCoordinates.sort(new PixelCoordinates.Pixel[]{new PixelCoordinates.Pixel("x", -0.1)});
            }
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Invalid input accepted");
    }
}
