package pavlov24.imagelab.transform;

import pavlov24.imagelab.model.SliderSpec;

import java.util.List;

/** Общая часть преобразований: метаданные вкладки и декларативный список ползунков. */
abstract class AbstractImageTransform implements ImageTransform {
    private final String id;
    private final String title;
    private final String description;
    private final List<SliderSpec> parameters;

    /** Сохраняет параметры, по которым UI строит вкладку без знания формулы обработки. */
    AbstractImageTransform(String id, String title, String description, SliderSpec... parameters) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.parameters = List.of(parameters);
    }

    @Override public final String id() { return id; }
    @Override public final String title() { return title; }
    @Override public final String description() { return description; }
    @Override public final List<SliderSpec> parameters() { return parameters; }

    /** Короткая фабрика, чтобы декларация параметров читалась как список настроек. */
    static SliderSpec slider(String id, String label, double min, double max, double step, double initial) {
        return new SliderSpec(id, label, min, max, step, initial);
    }
}
