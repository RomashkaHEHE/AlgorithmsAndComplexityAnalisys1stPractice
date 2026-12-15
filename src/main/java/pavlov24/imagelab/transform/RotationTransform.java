package pavlov24.imagelab.transform;

import pavlov24.imagelab.model.ImageData;

import java.util.Map;

/** Поворачивает изображение вокруг центра обратным преобразованием координат. */
public final class RotationTransform extends AbstractImageTransform {
    public RotationTransform() {
        super("rotation", "Поворот",
                "Обратное преобразование координат вокруг центра; билинейная интерполяция заполняет промежуточные позиции.",
                slider("angle", "Угол поворота", -180, 180, 1, 0));
    }

    @Override public ImageData apply(ImageData source, Map<String, Double> parameters) {
        double radians = Math.toRadians(parameters.getOrDefault("angle", 0.0));
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        // Погрешность sin/cos на углах, кратных 90°, не должна сдвигать пиксели за границу.
        if (Math.abs(cos) < 1e-12) cos = 0;
        if (Math.abs(sin) < 1e-12) sin = 0;

        double centerX = (source.width() - 1) / 2.0;
        double centerY = (source.height() - 1) / 2.0;
        ImageData result = ImageMatrices.newRgbImage(source.width(), source.height());
        for (int y = 0; y < source.height(); y++) {
            for (int x = 0; x < source.width(); x++) {
                double dx = x - centerX;
                double dy = y - centerY;
                double sourceX = centerX + cos * dx + sin * dy;
                double sourceY = centerY - sin * dx + cos * dy;
                result.setArgb(x, y, ImageMatrices.bilinear(source, sourceX, sourceY));
            }
        }
        return result;
    }
}
