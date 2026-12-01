package pavlov24.imagelab.model;

/** Декларативное описание ползунка: UI строит элемент управления по этим данным. */
public record SliderSpec(String id, String label, double min, double max, double step, double initialValue) {
    public SliderSpec {
        if (id == null || id.isBlank() || label == null || label.isBlank()) {
            throw new IllegalArgumentException("Slider id and label are required");
        }
        if (!(max > min) || !(step > 0) || initialValue < min || initialValue > max) {
            throw new IllegalArgumentException("Invalid slider range, step, or initial value");
        }
    }
}
