package pavlov24.imagelab.ui;

import pavlov24.imagelab.animation.AnimationEffect;
import pavlov24.imagelab.animation.AnimationEffects;
import pavlov24.imagelab.animation.AnimationKind;
import pavlov24.imagelab.model.ImageData;
import pavlov24.imagelab.model.SliderSpec;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/** Универсальный интерфейс анимации; формулы эффектов находятся в отдельном пакете. */
final class AnimationTab extends JPanel {
    private final ImagePreview sourcePreview = new ImagePreview();
    private final ImagePreview resultPreview = new ImagePreview();
    private final JPanel parametersPanel = new JPanel(new GridLayout(0, 2, 12, 4));
    private final JLabel status = new JLabel("Выберите режим анимации.");
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread thread = new Thread(r, "image-animation");
        thread.setDaemon(true);
        return thread;
    });
    private final AtomicLong generation = new AtomicLong();
    private final Map<String, Double> values = new LinkedHashMap<>();
    private ImageData source;
    private AnimationKind kind = AnimationKind.APPEAR;
    private AnimationEffect effect;
    private ScheduledFuture<?> animation;

    AnimationTab(ImageData source) {
        super(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        setBackground(new Color(247, 249, 252));
        add(new JLabel("<html>Выберите эффект. Параметры создаются по декларации обработчика; кадры рассчитываются в фоновом потоке.</html>"), BorderLayout.NORTH);

        JPanel previews = new JPanel(new GridLayout(1, 2, 12, 0));
        previews.setOpaque(false);
        previews.add(column("Исходное изображение", sourcePreview));
        previews.add(column("Кадр анимации", resultPreview));
        add(previews, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        bottom.setOpaque(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setOpaque(false);
        JButton appear = new JButton("Появление");
        JButton disappear = new JButton("Исчезновение");
        JButton loop = new JButton("Зацикленный эффект");
        JButton start = new JButton("Запустить");
        JButton stop = new JButton("Остановить");
        appear.addActionListener(event -> select(AnimationKind.APPEAR));
        disappear.addActionListener(event -> select(AnimationKind.DISAPPEAR));
        loop.addActionListener(event -> select(AnimationKind.LOOP));
        start.addActionListener(event -> start());
        stop.addActionListener(event -> stop());
        buttons.add(appear);
        buttons.add(disappear);
        buttons.add(loop);
        buttons.add(start);
        buttons.add(stop);
        bottom.add(buttons, BorderLayout.NORTH);
        parametersPanel.setOpaque(false);
        bottom.add(parametersPanel, BorderLayout.CENTER);
        bottom.add(status, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        setSource(source);
        select(kind);
    }

    void setSource(ImageData image) {
        stop();
        source = image;
        sourcePreview.setImage(image.toBufferedImage());
        resultPreview.setImage(image.toBufferedImage());
    }

    /** Выбирает зарегистрированный эффект и строит элементы управления по его параметрам. */
    private void select(AnimationKind selectedKind) {
        stop();
        kind = selectedKind;
        effect = AnimationEffects.forKind(kind);
        values.clear();
        parametersPanel.removeAll();
        List<SliderSpec> specifications = effect.parameters();
        for (SliderSpec specification : specifications) {
            values.put(specification.id(), specification.initialValue());
            parametersPanel.add(createSlider(specification));
        }
        parametersPanel.revalidate();
        parametersPanel.repaint();
        status.setText("Эффект: " + effect.title());
    }

    private JPanel createSlider(SliderSpec specification) {
        JPanel panel = new JPanel(new BorderLayout(4, 2));
        panel.setOpaque(false);
        JLabel label = new JLabel();
        int ticks = (int) Math.round((specification.max() - specification.min()) / specification.step());
        int initialTick = (int) Math.round((specification.initialValue() - specification.min()) / specification.step());
        JSlider slider = new JSlider(0, ticks, initialTick);
        Runnable update = () -> {
            double value = Math.min(specification.max(), specification.min() + slider.getValue() * specification.step());
            values.put(specification.id(), value);
            label.setText(specification.label() + ": " + new DecimalFormat("0.##").format(value));
        };
        update.run();
        slider.addChangeListener(event -> update.run());
        panel.add(label, BorderLayout.NORTH);
        panel.add(slider, BorderLayout.CENTER);
        return panel;
    }

    /** Планирует показ кадров; выбранный эффект выполняет все расчёты пикселей. */
    private void start() {
        stop();
        if (source == null || effect == null) return;
        long token = generation.incrementAndGet();
        long startedAt = System.nanoTime();
        double duration = values.getOrDefault("duration", 3.0);
        ImageData input = source;
        AnimationEffect selectedEffect = effect;
        Map<String, Double> parameters = Map.copyOf(values);
        status.setText("Анимация выполняется: " + selectedEffect.title());

        animation = executor.scheduleAtFixedRate(() -> {
            if (generation.get() != token) return;
            double elapsed = (System.nanoTime() - startedAt) / 1_000_000_000.0;
            double progress = selectedEffect.kind() == AnimationKind.LOOP
                    ? (elapsed % duration) / duration
                    : Math.min(1, elapsed / duration);
            ImageData frame = selectedEffect.render(input, progress, parameters);
            SwingUtilities.invokeLater(() -> {
                if (generation.get() != token) return;
                resultPreview.setImage(frame.toBufferedImage());
                if (selectedEffect.kind() != AnimationKind.LOOP && progress >= 1) {
                    status.setText("Анимация завершена.");
                    stop();
                }
            });
        }, 0, 33, TimeUnit.MILLISECONDS);
    }

    private void stop() {
        generation.incrementAndGet();
        if (animation != null) {
            animation.cancel(true);
            animation = null;
        }
    }

    private JPanel column(String title, ImagePreview preview) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setOpaque(false);
        panel.add(new JLabel(title), BorderLayout.NORTH);
        preview.setBorder(BorderFactory.createLineBorder(new Color(207, 215, 226)));
        panel.add(preview, BorderLayout.CENTER);
        return panel;
    }
}
