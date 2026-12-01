package pavlov24.imagelab.model;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Модель растрового изображения для преобразований.
 * Хранит пиксели и размеры; AWT BufferedImage используется только для чтения/показа на границах приложения.
 */
public final class ImageData {
    private final BufferedImage raster;

    private ImageData(BufferedImage raster) {
        this.raster = Objects.requireNonNull(raster, "raster");
    }

    /** Создаёт пустое RGB-изображение с заданными размерами. */
    public static ImageData createRgb(int width, int height) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Image dimensions must be positive");
        return new ImageData(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB));
    }

    /** Копирует AWT-изображение, чтобы отделить модель от внешних изменений исходного объекта. */
    public static ImageData from(BufferedImage raster) {
        Objects.requireNonNull(raster, "raster");
        BufferedImage copy = new BufferedImage(raster.getWidth(), raster.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < raster.getHeight(); y++) {
            for (int x = 0; x < raster.getWidth(); x++) copy.setRGB(x, y, raster.getRGB(x, y));
        }
        return new ImageData(copy);
    }

    /** Загружает изображение через стандартный ImageIO и сообщает об ошибке неподдерживаемого формата. */
    public static ImageData read(Path path) throws IOException {
        BufferedImage raster = ImageIO.read(path.toFile());
        if (raster == null) throw new IOException("Unsupported image format: " + path);
        return from(raster);
    }

    /** Возвращает число пикселей по горизонтали. */
    public int width() { return raster.getWidth(); }
    /** Возвращает число пикселей по вертикали. */
    public int height() { return raster.getHeight(); }
    /** Возвращает упакованный цвет ARGB пикселя с координатами (x, y). */
    public int argbAt(int x, int y) { return raster.getRGB(x, y); }
    /** Записывает упакованный цвет ARGB пикселя с координатами (x, y). */
    public void setArgb(int x, int y, int argb) { raster.setRGB(x, y, argb); }

    /** Возвращает растровые данные для отображения или сохранения на границе с интерфейсом. */
    public BufferedImage toBufferedImage() { return raster; }
}
