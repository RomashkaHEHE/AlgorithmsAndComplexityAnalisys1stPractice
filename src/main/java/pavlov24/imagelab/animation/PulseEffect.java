package pavlov24.imagelab.animation;

import pavlov24.imagelab.model.ImageData;
import pavlov24.imagelab.model.SliderSpec;

import java.util.List;
import java.util.Map;

/** Создаёт циклическую пульсацию яркости исходного изображения. */
public final class PulseEffect implements AnimationEffect {
    // Период управляет скоростью цикла в UI; сила задаёт глубину изменения яркости.
    private static final List<SliderSpec> PARAMETERS = List.of(
            new SliderSpec("duration", "Период (с)", 1, 8, 0.5, 3),
            new SliderSpec("strength", "Интенсивность", 0, 1, 0.05, 0.5));

    @Override public String id() { return "pulse"; }
    @Override public String title() { return "Пульсация яркости"; }
    @Override public AnimationKind kind() { return AnimationKind.LOOP; }
    @Override public List<SliderSpec> parameters() { return PARAMETERS; }

    @Override public ImageData render(ImageData source, double progress, Map<String, Double> parameters) {
        double strength = parameters.getOrDefault("strength", 0.5);
        double wave = (1 - Math.cos(2 * Math.PI * progress)) / 2;
        double brightness = 1 - strength * wave;
        return AnimationEffectSupport.scaleByOpacity(source, (x, y) -> brightness);
    }
}
