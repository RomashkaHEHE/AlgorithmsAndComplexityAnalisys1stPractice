package pavlov24.imagelab.transform;

import pavlov24.imagelab.model.ImageData;
import pavlov24.imagelab.model.SliderSpec;

import java.util.List;
import java.util.Map;

/** Преобразование изображения; интерфейс строит элементы управления по метаданным его параметров. */
public interface ImageTransform {
    String id();
    String title();
    String description();
    List<SliderSpec> parameters();
    ImageData apply(ImageData source, Map<String, Double> values);
}
