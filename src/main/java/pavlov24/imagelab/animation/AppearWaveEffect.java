package pavlov24.imagelab.animation;

import pavlov24.imagelab.model.ImageData;
import pavlov24.imagelab.model.SliderSpec;

import java.util.List;
import java.util.Map;

/** Постепенно проявляет изображение слева направо мягкой движущейся волной. */
public final class AppearWaveEffect implements AnimationEffect {
    // Длительность использует планировщик в UI, а мягкость задаёт ширину переходной полосы.
    private static final List<SliderSpec> PARAMETERS = List.of(
            new SliderSpec("duration", "Длительность (с)", 1, 8, 0.5, 3),
            new SliderSpec("softness", "Мягкость границы", 0.01, 0.5, 0.01, 0.08));

    @Override public String id() { return "appear-wave"; }
    @Override public String title() { return "Появление волной"; }
    @Override public AnimationKind kind() { return AnimationKind.APPEAR; }
    @Override public List<SliderSpec> parameters() { return PARAMETERS; }

    @Override public ImageData render(ImageData source, double progress, Map<String, Double> parameters) {
        double softness = parameters.getOrDefault("softness", 0.08);
        return AnimationEffectSupport.scaleByOpacity(source, visibilityMask(source.width(), progress, softness));
    }

    static AnimationEffectSupport.AlphaFunction visibilityMask(int width, double progress, double softness) {
        // Фронт проходит ещё одну ширину перехода, чтобы крайние кадры были полностью чёрным и исходным.
        double front = progress * (1 + softness);
        return (x, y) -> {
            double position = width == 1 ? 0.5 : (double) x / (width - 1);
            return AnimationEffectSupport.smooth((front - position) / softness);
        };
    }
}
