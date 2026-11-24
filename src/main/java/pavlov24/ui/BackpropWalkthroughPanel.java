package pavlov24.ui;

import pavlov24.training.BackpropExample;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

/** Интерактивный разбор backprop: один шаг алгоритма раскрывается за одно нажатие. */
public final class BackpropWalkthroughPanel extends JPanel {
    /** Численные данные и операции модели; не содержит кода Swing или текстовой разметки. */
    private final BackpropExample example = new BackpropExample();
    /** Форматирует вычисленные значения как объяснения для интерфейса. */
    private final BackpropWalkthroughPresenter presenter = new BackpropWalkthroughPresenter();
    /** Диаграмма сети, отображающая значения из {@link #example}. */
    private final TinyNetworkDiagram diagram = new TinyNetworkDiagram(example);
    /** Текущий этап показа; это состояние интерфейса, а не часть численной модели. */
    private BackpropPhase phase = BackpropPhase.START;
    /** Число завершённых обновлений параметров в текущем демонстрационном сеансе. */
    private int iteration;
    private final JLabel phaseLabel = new JLabel();
    private final JLabel iterationLabel = new JLabel();
    private final JButton nextButton = new JButton();
    private final JEditorPane details = new JEditorPane();

    /** Создаёт панель пошагового объяснения и соединяет её управление, модель и отображение. */
    public BackpropWalkthroughPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setBackground(new Color(246, 248, 252));

        JPanel heading = new JPanel(new BorderLayout(8, 6));
        heading.setOpaque(false);
        JLabel title = new JLabel("Backpropagation по шагам на сети 2 → 2 → 1");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setForeground(new Color(27, 40, 60));
        heading.add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);
        phaseLabel.setFont(phaseLabel.getFont().deriveFont(Font.BOLD, 14f));
        iterationLabel.setForeground(new Color(87, 101, 120));
        nextButton.addActionListener(event -> {
            advanceVisualization();
            refreshView();
        });
        JButton resetButton = new JButton("Сбросить веса");
        resetButton.addActionListener(event -> {
            example.reset();
            phase = BackpropPhase.START;
            iteration = 0;
            refreshView();
        });
        controls.add(nextButton);
        controls.add(resetButton);
        controls.add(phaseLabel);
        controls.add(iterationLabel);
        heading.add(controls, BorderLayout.SOUTH);
        add(heading, BorderLayout.NORTH);

        details.setContentType("text/html");
        details.setEditable(false);
        details.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        details.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        details.setBackground(Color.WHITE);
        details.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JScrollPane explanation = new JScrollPane(details);
        explanation.setBorder(BorderFactory.createTitledBorder("Формула и подстановка чисел"));

        JSplitPane content = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, diagram, explanation);
        content.setResizeWeight(0.66);
        content.setBorder(null);
        add(content, BorderLayout.CENTER);

        refreshView();
    }

    /** Синхронизирует подписи, текст и диаграмму с текущим состоянием визуализации. */
    private void refreshView() {
        phaseLabel.setText(phase.title());
        iterationLabel.setText("Итерация " + iteration);
        nextButton.setText(presenter.nextButtonText(phase));
        details.setText(renderDetails(presenter.details(example, phase, iteration)));
        details.setCaretPosition(0);
        diagram.refresh(phase);
    }

    /** Меняет состояние отображения и вызывает соответствующий шаг математической модели. */
    /** Меняет состояние отображения и вызывает соответствующий шаг математической модели. */
    private void advanceVisualization() {
        switch (phase) {
            case START -> {
                example.calculateHiddenLayer();
                phase = BackpropPhase.HIDDEN_FORWARD;
            }
            case HIDDEN_FORWARD -> {
                example.calculateOutputAndLoss();
                phase = BackpropPhase.OUTPUT_FORWARD;
            }
            case OUTPUT_FORWARD -> {
                example.calculateOutputDelta();
                phase = BackpropPhase.OUTPUT_DELTA;
            }
            case OUTPUT_DELTA -> {
                example.calculateHiddenDeltas();
                phase = BackpropPhase.HIDDEN_DELTA;
            }
            case HIDDEN_DELTA -> {
                example.calculateGradients();
                phase = BackpropPhase.GRADIENTS;
            }
            case GRADIENTS -> {
                example.updateWeights();
                phase = BackpropPhase.UPDATE;
            }
            case UPDATE -> {
                iteration++;
                example.clearStepValues();
                phase = BackpropPhase.START;
            }
        }
    }

    /** Преобразует строки объяснения в HTML-блоки с отдельным оформлением формул и результатов. */
    private String renderDetails(String text) {
        StringBuilder html = new StringBuilder("<html><head><style>")
                .append("body{font-family:sans-serif;font-size:13px;color:#26364b;}")
                .append("p{margin:5px 0 9px 0;line-height:1.35;}")
                .append("h3{font-size:14px;color:#1769aa;margin:12px 0 5px 0;}")
                .append(".eq{background:#f1f5fa;border-left:3px solid #4a83bd;padding:7px 9px;margin:5px 0;")
                .append("font-family:monospace;font-size:12px;line-height:1.4;}")
                .append(".answer{background:#edf7f2;border-left-color:#38976c;font-weight:bold;}")
                .append(".note{color:#52647c;}")
                .append("</style></head><body>");
        for (String rawLine : text.split("\\R")) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;
            String escaped = escapeHtml(line);
            if (line.startsWith("НЕЙРОН ")) {
                html.append("<h3>").append(escaped).append("</h3>");
            } else if (line.startsWith("Формула:") || line.startsWith("Функция ошибки:")
                    || line.startsWith("Подстановка:")
                    || line.startsWith("Активация:") || line.startsWith("Прогноз:")) {
                html.append("<div class='eq'>").append(escaped).append("</div>");
            } else if (line.startsWith("Результат:") || line.startsWith("Итог:")) {
                html.append("<div class='eq answer'>").append(escaped).append("</div>");
            } else if (line.contains("∂L/") || line.contains(" = ")) {
                html.append("<div class='eq'>").append(escaped).append("</div>");
            } else {
                html.append("<p class='note'>").append(escaped).append("</p>");
            }
        }
        return html.append("</body></html>").toString();
    }

    /** Экранирует символы, которые иначе интерпретировались бы как HTML-разметка. */
    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
