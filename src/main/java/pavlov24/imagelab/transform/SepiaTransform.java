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
        // TODO: вычислите яркость каждого пикселя, получите оттенок сепии и смешайте его
        // с исходными RGB-каналами по параметру amount (0 — исходник, 1 — полная сепия).
        return source;
    }

    private int mix(int original, int sepia, double amount) {
        return ImageMatrices.clamp((int) Math.round(original * (1 - amount) + sepia * amount));
    }
}
