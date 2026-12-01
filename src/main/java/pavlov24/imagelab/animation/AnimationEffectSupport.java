package pavlov24.imagelab.animation;

import pavlov24.imagelab.model.ImageData;

/** Общие вспомогательные операции для попиксельных обработчиков анимации. */
final class AnimationEffectSupport {
    private AnimationEffectSupport() {}

    /**
     * Строит кадр, умножая каждый RGB-канал пикселя на рассчитанную непрозрачность.
     * Нулевая непрозрачность даёт чёрный фон, единичная сохраняет исходный цвет.
     */
    static ImageData scaleByOpacity(ImageData source, AlphaFunction alphaFunction) {
        ImageData frame = ImageData.createRgb(source.width(), source.height());
        for (int y = 0; y < source.height(); y++) {
            for (int x = 0; x < source.width(); x++) {
                // Цвет хранится как ARGB; для нового непрозрачного кадра извлекаем RGB-компоненты.
                int argb = source.argbAt(x, y);
                int red = (argb >>> 16) & 0xFF;
                int green = (argb >>> 8) & 0xFF;
                int blue = argb & 0xFF;
                double alpha = clamp01(alphaFunction.at(x, y));
                int outRed = (int) Math.round(red * alpha);
                int outGreen = (int) Math.round(green * alpha);
                int outBlue = (int) Math.round(blue * alpha);
                frame.setArgb(x, y, (outRed << 16) | (outGreen << 8) | outBlue);
            }
        }
        return frame;
    }

    /** Плавная функция перехода: сначала ограничивает аргумент, затем сглаживает края фронта. */
    static double smooth(double value) {
        double x = clamp01(value);
        //return x * x * (3 - 2 * x);
        return (1 - Math.cos(Math.PI * x)) / 2;
    }

    /** Ограничивает дробное значение диапазоном от 0 до 1. */
    static double clamp01(double value) { return Math.max(0, Math.min(1, value)); }

    /** Вычисляет коэффициент видимости отдельно для пикселя с координатами (x, y). */
    @FunctionalInterface
    interface AlphaFunction { double at(int x, int y); }
}
