import pavlov24.data.ArrowDataset;
import pavlov24.training.*;
import java.nio.file.Path;
import java.util.Arrays;

public class CheckTraining {
    public static void main(String[] args) throws Exception {
        ArrowDataset train = ArrowDataset.loadCsv(Path.of("data/arrows-train.csv"));
        ArrowDataset test = ArrowDataset.loadCsv(Path.of("data/arrows-test.csv"));
        ArrowRecognizer model = new ArrowRecognizer(20261124L);
        ArrowRecognizer copy = new ArrowRecognizer(20261124L);
        double[] pixels = test.samples().get(0).pixels();
        double[] before = model.probabilities(pixels);
        assert Arrays.equals(before, copy.probabilities(pixels));
        assert Math.abs(ActivationFunctions.sigmoid(0) - 0.5) < 1e-12;
        assert ActivationFunctions.sigmoid(-1000) == 0;
        double[] prob = Softmax.probabilities(new double[]{1000, 1000, 999});
        assert Math.abs(prob[0] + prob[1] + prob[2] - 1) < 1e-12;
        assert prob[0] == prob[1] && prob[0] > prob[2];
        double start = model.evaluate(test).crossEntropy();
        System.out.printf("epoch=0 loss=%.6f accuracy=%.4f%n", start, model.evaluate(test).accuracy());
        for (int epoch = 1; epoch <= 10; epoch++) {
            double loss = model.trainEpoch(train, 32, 0.3);
            if (!Double.isFinite(loss)) throw new AssertionError();
            if (epoch == 1 || epoch == 5 || epoch == 10) {
                ArrowMetrics metrics = model.evaluate(test);
                System.out.printf("epoch=%d loss=%.6f accuracy=%.4f%n",
                        epoch, metrics.crossEntropy(), metrics.accuracy());
            }
        }
        assert !Arrays.equals(before, model.probabilities(pixels));
        assert model.evaluate(test).crossEntropy() < start;
        assert model.evaluate(test).accuracy() > 0.75;
        assert Double.isFinite(copy.trainEpoch(train, 37, 0.3));
    }
}
