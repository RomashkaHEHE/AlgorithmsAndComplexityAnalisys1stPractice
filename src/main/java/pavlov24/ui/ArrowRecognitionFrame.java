package pavlov24.ui;

import pavlov24.data.ArrowDataset;
import pavlov24.training.ArrowMetrics;
import pavlov24.training.ArrowRecognizer;
import pavlov24.training.NetworkWeights;
import pavlov24.training.TrainingPoint;
import pavlov24.training.TrainingUpdate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

/** Главное окно с отдельными вкладками распознавания и визуализации обучения. */
public final class ArrowRecognitionFrame extends JFrame {
    private static final int BATCH_SIZE = 32;
    private static final double LEARNING_RATE = 0.15;
    private static final int AUTO_EPOCHS = 30;

    private final ArrowRecognizer recognizer;
    private final ArrowDataset training;
    private final ArrowDataset testing;
    private final DrawingPanel drawingPanel;
    private final ProbabilityPanel probabilityPanel;
    private final TrainingHistoryPanel historyPanel;
    private final NetworkWeightsPanel weightsPanel;
    private final JLabel trainingStatus;
    private final JButton oneEpochButton;
    private final JButton autoTrainButton;
    private final JButton stopButton;
    private final List<TrainingPoint> history = new ArrayList<>();
    private volatile boolean stopRequested;
    private int completedEpochs;

    public ArrowRecognitionFrame(ArrowRecognizer recognizer, ArrowDataset training, ArrowDataset testing) {
        super("Распознавание стрелок 16 × 16");
        this.recognizer = recognizer;
        this.training = training;
        this.testing = testing;
        drawingPanel = new DrawingPanel();
        probabilityPanel = new ProbabilityPanel();
        historyPanel = new TrainingHistoryPanel();
        weightsPanel = new NetworkWeightsPanel();
        trainingStatus = new JLabel("Готово к обучению");
        oneEpochButton = new JButton("Одна эпоха");
        autoTrainButton = new JButton("Авто: " + AUTO_EPOCHS + " эпох");
        stopButton = new JButton("Стоп");
        buildInterface();
        initializeHistory();
        drawingPanel.setPixelsChangedListener(
                pixels -> probabilityPanel.setProbabilities(recognizer.probabilities(pixels)));
        probabilityPanel.setProbabilities(recognizer.probabilities(drawingPanel.pixels()));
    }

    private void buildInterface() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(900, 700));
        setLocationByPlatform(true);

        JTabbedPane mainTabs = new JTabbedPane();
        mainTabs.addTab("Распознавание", createRecognitionTab());
        mainTabs.addTab("Обучение и веса", createTrainingTab());
        mainTabs.addTab("Шаги backprop", new BackpropWalkthroughPanel());
        setContentPane(mainTabs);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createRecognitionTab() {
        JPanel root = new JPanel(new BorderLayout(18, 14));
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));
        root.setBackground(new Color(246, 248, 252));

        JLabel title = new JLabel("Нарисуйте стрелку на поле 16 × 16");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(new Color(27, 40, 60));
        root.add(title, BorderLayout.NORTH);

        JPanel drawingArea = new JPanel(new BorderLayout(18, 0));
        drawingArea.setOpaque(false);
        drawingPanel.setBorder(BorderFactory.createLineBorder(new Color(190, 201, 216), 1));
        drawingArea.add(drawingPanel, BorderLayout.CENTER);
        drawingArea.add(probabilityPanel, BorderLayout.EAST);
        root.add(drawingArea, BorderLayout.CENTER);

        JButton clearButton = new JButton("Очистить поле");
        clearButton.setMnemonic(KeyEvent.VK_C);
        clearButton.addActionListener(event -> drawingPanel.clear());
        JLabel hint = new JLabel("Рисуйте мышью; вероятности пересчитываются сразу.");
        hint.setForeground(new Color(83, 96, 116));
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(clearButton, BorderLayout.WEST);
        footer.add(hint, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private JPanel createTrainingTab() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        root.setBackground(new Color(246, 248, 252));

        oneEpochButton.addActionListener(event -> trainInBackground(1));
        autoTrainButton.addActionListener(event -> trainInBackground(AUTO_EPOCHS));
        stopButton.addActionListener(event -> {
            stopRequested = true;
            stopButton.setEnabled(false);
            trainingStatus.setText("Остановка после завершения текущей эпохи…");
        });
        stopButton.setEnabled(false);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);
        controls.add(oneEpochButton);
        controls.add(autoTrainButton);
        controls.add(stopButton);
        controls.add(trainingStatus);
        root.add(controls, BorderLayout.NORTH);

        JTabbedPane trainingTabs = new JTabbedPane();
        trainingTabs.addTab("Loss и точность", historyPanel);
        trainingTabs.addTab("Матрицы весов", weightsPanel);
        root.add(trainingTabs, BorderLayout.CENTER);
        return root;
    }

    private void initializeHistory() {
        ArrowMetrics trainMetrics = recognizer.evaluate(training);
        ArrowMetrics testMetrics = recognizer.evaluate(testing);
        history.add(new TrainingPoint(0, trainMetrics.crossEntropy(),
                testMetrics.crossEntropy(), testMetrics.accuracy()));
        historyPanel.setPoints(history);
        weightsPanel.setWeights(0, recognizer.weightsSnapshot());
        trainingStatus.setText(String.format("Эпоха 0 · test accuracy %.1f%%", testMetrics.accuracy() * 100.0));
    }

    private void trainInBackground(int epochs) {
        stopRequested = false;
        int firstEpoch = completedEpochs + 1;
        oneEpochButton.setEnabled(false);
        autoTrainButton.setEnabled(false);
        stopButton.setEnabled(epochs > 1);
        trainingStatus.setText("Обучение…");

        SwingWorker<Void, TrainingUpdate> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                for (int i = 0; i < epochs && !stopRequested; i++) {
                    recognizer.trainEpoch(training, BATCH_SIZE, LEARNING_RATE);
                    ArrowMetrics trainMetrics = recognizer.evaluate(training);
                    ArrowMetrics testMetrics = recognizer.evaluate(testing);
                    TrainingPoint point = new TrainingPoint(firstEpoch + i, trainMetrics.crossEntropy(),
                            testMetrics.crossEntropy(), testMetrics.accuracy());
                    publish(new TrainingUpdate(point, recognizer.weightsSnapshot()));
                }
                return null;
            }

            @Override
            protected void process(List<TrainingUpdate> updates) {
                for (TrainingUpdate update : updates) {
                    TrainingPoint point = update.metrics();
                    completedEpochs = point.epoch();
                    history.add(point);
                    trainingStatus.setText(String.format("Эпоха %d · train loss %.3f · test accuracy %.1f%%",
                            point.epoch(), point.trainLoss(), point.testAccuracy() * 100.0));
                    weightsPanel.setWeights(point.epoch(), update.weights());
                }
                historyPanel.setPoints(history);
                probabilityPanel.setProbabilities(recognizer.probabilities(drawingPanel.pixels()));
            }

            @Override
            protected void done() {
                oneEpochButton.setEnabled(true);
                autoTrainButton.setEnabled(true);
                stopButton.setEnabled(false);
                if (stopRequested) trainingStatus.setText("Обучение остановлено после эпохи " + completedEpochs);
            }
        };
        worker.execute();
    }
}
