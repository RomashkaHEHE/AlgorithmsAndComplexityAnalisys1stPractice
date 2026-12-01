package pavlov24.imagelab.animation;

import pavlov24.imagelab.model.ImageData;
import pavlov24.imagelab.model.SliderSpec;

import java.util.List;
import java.util.Map;

/** Обработчик кадров, который реализует студент; UI создаёт элементы управления по parameters(). */
public interface AnimationEffect {
    /** Идентификатор для регистрации и поиска эффекта в коде. */
    String id();
    /** Подпись эффекта для интерфейса и статуса анимации. */
    String title();
    /** Категория: появление, исчезновение или повторяющийся цикл. */
    AnimationKind kind();
    /** Параметры, по которым интерфейс автоматически создаёт ползунки. */
    List<SliderSpec> parameters();

    /**
     * Строит новый кадр по исходному изображению, прогрессу от 0 до 1 и значениям параметров.
     * Реализация не должна изменять source: следующий кадр снова строится из исходной картинки.
     */
    ImageData render(ImageData source, double progress, Map<String, Double> parameters);
}
