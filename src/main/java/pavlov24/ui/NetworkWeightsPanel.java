package pavlov24.ui;

import pavlov24.training.NetworkWeights;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;

/** Визуализация выбранного столбца W1 и всей матрицы W2. */
public final class NetworkWeightsPanel extends JPanel {
    private static final String[] CLASS_LABELS = {"↑", "→", "↓", "←"};

    private final JComboBox<Integer> hiddenNeuronSelector;
    private final JLabel deltaSummaryLabel;
    private final WeightHeatmapPanel inputHeatmap;
    private final WeightHeatmapPanel outputHeatmap;
    private final WeightChangePanel changePanel;
    private NetworkWeights currentWeights;

    public NetworkWeightsPanel() {
        super(new BorderLayout(8, 8));
        hiddenNeuronSelector = new JComboBox<>();
        for (int h = 0; h < 32; h++) hiddenNeuronSelector.addItem(h);
        deltaSummaryLabel = new JLabel("Начальные веса");
        inputHeatmap = new WeightHeatmapPanel("W₁: пиксели → нейрон", 16, 16, null);
        outputHeatmap = new WeightHeatmapPanel("W₂: нейроны → направления", 32, 4, CLASS_LABELS);
        changePanel = new WeightChangePanel();
        inputHeatmap.setPreferredSize(new Dimension(390, 360));
        outputHeatmap.setPreferredSize(new Dimension(300, 360));
        setPreferredSize(new Dimension(850, 560));

        JPanel controls = new JPanel(new BorderLayout(10, 0));
        controls.setBackground(Color.WHITE);
        controls.add(new JLabel("Скрытый нейрон W₁:"), BorderLayout.WEST);
        controls.add(hiddenNeuronSelector, BorderLayout.CENTER);
        controls.add(deltaSummaryLabel, BorderLayout.EAST);
        controls.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 8, 2, 8));

        JPanel heatmaps = new JPanel(new GridLayout(1, 2, 10, 0));
        heatmaps.setBackground(Color.WHITE);
        heatmaps.add(inputHeatmap);
        heatmaps.add(outputHeatmap);
        add(controls, BorderLayout.NORTH);
        add(heatmaps, BorderLayout.CENTER);
        add(changePanel, BorderLayout.SOUTH);

        hiddenNeuronSelector.addActionListener(event -> updateInputHeatmap());
        setBackground(Color.WHITE);
        setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new Color(215, 222, 232)),
                javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8)));
    }

    public void setWeights(int epoch, NetworkWeights weights) {
        currentWeights = weights;
        double[][] outputMatrix = new double[weights.hiddenSize()][weights.outputSize()];
        for (int h = 0; h < weights.hiddenSize(); h++) {
            for (int o = 0; o < weights.outputSize(); o++) {
                outputMatrix[h][o] = weights.outputWeight(h, o);
            }
        }
        outputHeatmap.setValues(outputMatrix, CLASS_LABELS);
        String summary = changePanel.addSnapshot(epoch, weights);
        deltaSummaryLabel.setText(summary);
        updateInputHeatmap();
    }

    private void updateInputHeatmap() {
        if (currentWeights == null) return;
        int hiddenNeuron = (Integer) hiddenNeuronSelector.getSelectedItem();
        double[][] pixels = new double[16][16];
        for (int row = 0; row < 16; row++) {
            for (int column = 0; column < 16; column++) {
                pixels[row][column] = currentWeights.inputWeight(row * 16 + column, hiddenNeuron);
            }
        }
        inputHeatmap.setValues(pixels, null);
    }
}
