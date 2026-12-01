package pavlov24.imagelab.animation;

import java.util.List;

/** Реестр примеров эффектов; новый обработчик добавляется сюда без изменения UI. */
public final class AnimationEffects {
    private AnimationEffects() {}

    /** Возвращает эффекты, которые интерфейс может показать пользователю. */
    public static List<AnimationEffect> all() {
        return List.of(new AppearWaveEffect(), new DisappearWaveEffect(), new PulseEffect());
    }

    /** Находит демонстрационный эффект для выбранной категории задания. */
    public static AnimationEffect forKind(AnimationKind kind) {
        return all().stream()
                .filter(effect -> effect.kind() == kind)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No animation effect for " + kind));
    }
}
