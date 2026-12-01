package pavlov24.imagelab.transform;

import java.util.List;

/** Реестр преобразований, которые отображаются отдельными вкладками приложения. */
public final class Transforms {
    private Transforms() {}

    public static List<ImageTransform> all() {
        return List.of(
                new ChannelMixTransform(),
                new MatrixBlurTransform(),
                new RotationTransform(),
                new SepiaTransform());
    }
}
