package pavlov24.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Набор примеров из CSV: направление, затем 256 пикселей 16x16. */
public final class ArrowDataset {
    private final List<ArrowSample> samples;

    public ArrowDataset(List<ArrowSample> samples) {
        if (samples.isEmpty()) throw new IllegalArgumentException("Набор данных пуст");
        this.samples = Collections.unmodifiableList(new ArrayList<>(samples));
    }

    public List<ArrowSample> samples() { return samples; }
    public int size() { return samples.size(); }

    public static ArrowDataset loadCsv(Path path) throws IOException {
        List<ArrowSample> samples = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String header = reader.readLine();
            if (header == null) throw new IOException("Пустой CSV: " + path);
            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;
                String[] fields = line.split(",");
                if (fields.length != ArrowSample.PIXEL_COUNT + 1) {
                    throw new IOException("Строка " + lineNumber + ": ожидалось 257 полей");
                }
                ArrowDirection direction;
                try {
                    direction = ArrowDirection.valueOf(fields[0]);
                } catch (IllegalArgumentException e) {
                    throw new IOException("Строка " + lineNumber + ": неизвестный класс " + fields[0], e);
                }
                double[] pixels = new double[ArrowSample.PIXEL_COUNT];
                try {
                    for (int i = 0; i < pixels.length; i++) pixels[i] = Double.parseDouble(fields[i + 1]);
                } catch (NumberFormatException e) {
                    throw new IOException("Строка " + lineNumber + ": пиксель не является числом", e);
                }
                samples.add(new ArrowSample(pixels, direction));
            }
        }
        return new ArrowDataset(samples);
    }
}
