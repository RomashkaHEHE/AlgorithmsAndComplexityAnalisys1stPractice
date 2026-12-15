import pavlov24.imagelab.animation.*;
import pavlov24.imagelab.model.ImageData;
import pavlov24.imagelab.transform.*;
import java.util.Map;

public class CheckImages {
    static int rgb(ImageData image, int x, int y) {
        return image.argbAt(x, y) & 0xffffff;
    }

    public static void main(String[] args) {
        ImageData image = ImageData.createRgb(3, 2);
        image.setArgb(0, 0, 0xffffff);
        image.setArgb(2, 1, 0x806040);
        ImageData mixed = new ChannelMixTransform().apply(image, Map.of("r", 50.0, "b", 0.0));
        assert rgb(mixed, 2, 1) == 0x406000;
        ImageData rotated = new RotationTransform().apply(image, Map.of("angle", 180.0));
        assert rgb(rotated, 0, 0) == 0x806040 && rgb(rotated, 2, 1) == 0xffffff;
        ImageData sepia = new SepiaTransform().apply(image, Map.of("amount", 0.0));
        assert rgb(sepia, 2, 1) == 0x806040;
        assert rgb(new SepiaTransform().apply(image, Map.of()), 0, 0) == 0xffffcc;
        MatrixBlurTransform blur = new MatrixBlurTransform();
        ImageData simple = blur.apply(image, Map.of("algorithm", 0.0));
        ImageData blocked = blur.apply(image, Map.of("algorithm", 1.0));
        assert rgb(simple, 0, 0) == 0x404040;
        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < 3; x++) {
                assert rgb(simple, x, y) == rgb(blocked, x, y);
            }
        }
        AppearWaveEffect appear = new AppearWaveEffect();
        DisappearWaveEffect disappear = new DisappearWaveEffect();
        PulseEffect pulse = new PulseEffect();
        assert rgb(appear.render(image, 0, Map.of()), 0, 0) == 0;
        assert rgb(appear.render(image, 1, Map.of()), 2, 1) == 0x806040;
        assert rgb(disappear.render(image, 0, Map.of()), 0, 0) == 0xffffff;
        assert rgb(disappear.render(image, 1, Map.of()), 2, 1) == 0;
        assert rgb(pulse.render(image, 0.5, Map.of()), 0, 0) == 0x808080;
        assert rgb(pulse.render(image, 1, Map.of()), 0, 0) == 0xffffff;
        assert rgb(image, 0, 0) == 0xffffff;
        System.out.println("OK: RGB, blur, rotation, sepia, appearance, disappearance, pulse");
    }
}
