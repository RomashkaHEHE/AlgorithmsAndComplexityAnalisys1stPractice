import java.util.ArrayList;
import java.util.List;

public class PixelCoordinates {
    public static class Pixel {
        public final String name;
        public final double coordinate;

        public Pixel(String name, double coordinate) {
            this.name = name;
            this.coordinate = coordinate;
        }

        public String toString() {
            return name + ":" + coordinate;
        }
    }

    public static void sort(Pixel[] pixels) {
        int n = pixels.length;
        List<List<Pixel>> buckets = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            buckets.add(new ArrayList<>());
        }
        for (Pixel pixel : pixels) {
            if (!(pixel.coordinate >= 0 && pixel.coordinate < 1)) {
                throw new IllegalArgumentException();
            }
            int index = Math.min(n - 1, (int) (pixel.coordinate * n));
            buckets.get(index).add(pixel);
        }

        int index = 0;
        for (List<Pixel> bucket : buckets) {
            for (int i = 1; i < bucket.size(); i++) {
                Pixel value = bucket.get(i);
                int j = i - 1;
                while (j >= 0 && bucket.get(j).coordinate > value.coordinate) {
                    bucket.set(j + 1, bucket.get(j));
                    j--;
                }
                bucket.set(j + 1, value);
            }
            for (Pixel pixel : bucket) {
                pixels[index++] = pixel;
            }
        }
    }
}
