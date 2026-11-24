package pavlov24.data;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Создаёт сбалансированные синтетические изображения стрелок и сохраняет их в CSV. */
public final class ArrowDatasetGenerator {
    private ArrowDatasetGenerator() { }

    public static void main(String[] args) throws IOException {
        Path output = args.length > 0 ? Path.of(args[0]) : Path.of("data");
        int trainPerClass = args.length > 1 ? Integer.parseInt(args[1]) : 160;
        int testPerClass = args.length > 2 ? Integer.parseInt(args[2]) : 40;
        long seed = args.length > 3 ? Long.parseLong(args[3]) : 20261124L;
        Files.createDirectories(output);
        writeCsv(output.resolve("arrows-train.csv"), createDataset(trainPerClass, seed));
        writeCsv(output.resolve("arrows-test.csv"), createDataset(testPerClass, seed + 1));
        System.out.printf("Созданы arrows-train.csv (%d примеров/класс) и arrows-test.csv (%d примеров/класс)%n",
                trainPerClass, testPerClass);
    }

    public static List<ArrowSample> createDataset(int perClass, long seed) {
        if (perClass < 1) throw new IllegalArgumentException("Число примеров на класс должно быть положительным");
        Random random = new Random(seed);
        List<ArrowSample> samples = new ArrayList<>(perClass * ArrowDirection.values().length);
        for (ArrowDirection direction : ArrowDirection.values()) {
            for (int i = 0; i < perClass; i++) samples.add(new ArrowSample(draw(direction, random), direction));
        }
        return samples;
    }

    private static double[] draw(ArrowDirection direction, Random random) {
        double[] pixels = new double[ArrowSample.PIXEL_COUNT];
        double baseAngle = Math.atan2(direction.dy(), direction.dx());
        double angle = baseAngle + random.nextDouble(-0.055, 0.055);
        double ux = Math.cos(angle), uy = Math.sin(angle);
        double vx = -uy, vy = ux;
        double scale = random.nextDouble(0.88, 1.03);
        double centerX = 7.5 + random.nextDouble(-0.9, 0.9);
        double centerY = 7.5 + random.nextDouble(-0.9, 0.9);
        double shaftRadius = random.nextDouble(0.62, 1.05);
        double headRadius = random.nextDouble(0.55, 0.95);

        for (int y = 0; y < ArrowSample.SIDE; y++) {
            for (int x = 0; x < ArrowSample.SIDE; x++) {
                double rx = x - centerX, ry = y - centerY;
                double along = rx * ux + ry * uy;
                double across = rx * vx + ry * vy;
                boolean shaft = along >= -6.2 * scale && along <= 1.5 * scale
                        && Math.abs(across) <= shaftRadius;
                boolean upperHead = nearSegment(along, across, 1.0 * scale, 0.0,
                        5.8 * scale, -3.9 * scale, headRadius);
                boolean lowerHead = nearSegment(along, across, 1.0 * scale, 0.0,
                        5.8 * scale, 3.9 * scale, headRadius);
                if (shaft || upperHead || lowerHead) pixels[y * ArrowSample.SIDE + x] = 1.0;
            }
        }

        // Немного меняем пиксели, чтобы модель не запоминала один идеальный шаблон.
        int noiseCount = random.nextInt(4);
        for (int i = 0; i < noiseCount; i++) {
            int pixel = random.nextInt(pixels.length);
            pixels[pixel] = 1.0 - pixels[pixel];
        }
        return pixels;
    }

    private static boolean nearSegment(double x, double y, double ax, double ay,
                                       double bx, double by, double radius) {
        double dx = bx - ax, dy = by - ay;
        double lengthSquared = dx * dx + dy * dy;
        double t = ((x - ax) * dx + (y - ay) * dy) / lengthSquared;
        t = Math.max(0.0, Math.min(1.0, t));
        double nearestX = ax + t * dx, nearestY = ay + t * dy;
        double deltaX = x - nearestX, deltaY = y - nearestY;
        return deltaX * deltaX + deltaY * deltaY <= radius * radius;
    }

    private static void writeCsv(Path path, List<ArrowSample> samples) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write("label");
            for (int i = 0; i < ArrowSample.PIXEL_COUNT; i++) writer.write(",p" + i);
            writer.newLine();
            for (ArrowSample sample : samples) {
                writer.write(sample.direction().name());
                for (double pixel : sample.pixels()) writer.write("," + (pixel >= 0.5 ? "1" : "0"));
                writer.newLine();
            }
        }
    }
}
