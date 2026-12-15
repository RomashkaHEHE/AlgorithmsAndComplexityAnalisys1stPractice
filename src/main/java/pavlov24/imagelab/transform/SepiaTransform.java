package pavlov24.imagelab.transform;

import pavlov24.imagelab.model.ImageData;

import java.awt.Color;
import java.util.Map;

/** Пример творческого эффекта: смешивает исходные цвета с оттенком сепии. */
public final class SepiaTransform extends AbstractImageTransform {
    public SepiaTransform() {
        super("creative", "Творческий эффект",
                "Сепия как смешивание RGB-каналов. Ползунок задаёт долю эффекта.",
                slider("amount", "Интенсивность сепии", 0, 1, 0.01, 1));
    }

    @Override public ImageData apply(ImageData source, Map<String, Double> parameters) {
        double amount = parameters.getOrDefault("amount", 1.0);
        ImageData result = ImageMatrices.newRgbImage(source.width(), source.height());
        for (int y = 0; y < source.height(); y++) {
            for (int x = 0; x < source.width(); x++) {
                Color pixel = new Color(source.argbAt(x, y));
                double gray = 0.299 * pixel.getRed() + 0.587 * pixel.getGreen() + 0.114 * pixel.getBlue();
                int sepiaRed = ImageMatrices.clamp((int) Math.round(gray * 1.2));
                int sepiaGreen = (int) Math.round(gray);
                int sepiaBlue = (int) Math.round(gray * 0.8);
                int red = mix(pixel.getRed(), sepiaRed, amount);
                int green = mix(pixel.getGreen(), sepiaGreen, amount);
                int blue = mix(pixel.getBlue(), sepiaBlue, amount);
                result.setArgb(x, y, new Color(red, green, blue).getRGB());
            }
        }
        return result;
    }

    private int mix(int original, int sepia, double amount) {
        return ImageMatrices.clamp((int) Math.round(original * (1 - amount) + sepia * amount));
    }
}
