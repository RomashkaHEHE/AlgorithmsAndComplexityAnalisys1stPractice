package pavlov24.imagelab.ui;

import pavlov24.imagelab.model.ImageData;
import pavlov24.imagelab.transform.ImageTransform;
import pavlov24.imagelab.transform.Transforms;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public final class ImageLabFrame extends JFrame {
    private final List<TransformTab> transformTabs = new ArrayList<>();
    private final List<AnimationTab> animationTabs = new ArrayList<>();
    private final JLabel imageInfo = new JLabel();
    private ImageData source = ImageData.from(demoImage());

    public ImageLabFrame() {
        super("Матрицы и обработка изображений — лаборатория преподавателя");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1050, 760));
        setLayout(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout(10, 6));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        header.setBackground(new Color(241, 245, 250));
        JLabel title = new JLabel("Матрицы как инструмент обработки изображений");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        header.add(title, BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton open = new JButton("Открыть изображение…"), reset = new JButton("Вернуть демо-изображение");
        open.addActionListener(e -> openImage());
        reset.addActionListener(e -> setSource(ImageData.from(demoImage())));
        actions.add(open);
        actions.add(reset);
        actions.add(imageInfo);
        header.add(actions, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        for (ImageTransform t : Transforms.all()) {
            TransformTab panel = new TransformTab(t, source);
            transformTabs.add(panel);
            tabs.addTab(t.title(), panel);
        }
        tabs.addTab("Сравнение матриц", new MatrixComparisonTab());
        AnimationTab animation = new AnimationTab(source);
        animationTabs.add(animation);
        tabs.addTab("Анимация", animation);
        add(tabs, BorderLayout.CENTER);
        setSource(source);
        setLocationByPlatform(true);
        pack();
        setLocationRelativeTo(null);
    }

    private void openImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Изображения PNG, JPEG, GIF, BMP", "png", "jpg", "jpeg", "gif", "bmp"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        new SwingWorker<ImageData, Void>() {
            protected ImageData doInBackground() throws Exception {
                return ImageData.read(file.toPath());
            }

            protected void done() {
                try {
                    setSource(get());
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(ImageLabFrame.this, "Не удалось открыть изображение: " + e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void setSource(ImageData image) {
        source = image;
        imageInfo.setText(image.width() + " × " + image.height());
        for (TransformTab tab : transformTabs) tab.setSource(image);
        for (AnimationTab tab : animationTabs) tab.setSource(image);
    }

    private static BufferedImage demoImage() {
        int w = 420, h = 300;
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setPaint(new RadialGradientPaint(w * .5f, h * .48f, Math.max(w, h) * .75f, new float[]{0f, 1f}, new Color[]{new Color(255, 221, 130), new Color(39, 77, 132)}));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(39, 101, 83));
        int[] xs = {0, 70, 145, 230, 310, 420};
        int[] ys = {220, 135, 210, 105, 205, 125};
        g.fillPolygon(xs, ys, xs.length);
        g.setColor(new Color(248, 246, 236));
        g.fillOval(285, 38, 62, 62);
        g.setColor(new Color(248, 135, 72));
        g.fillRoundRect(80, 205, 86, 52, 16, 16);
        g.setColor(new Color(35, 42, 55));
        g.fillOval(98, 221, 10, 10);
        g.fillOval(138, 221, 10, 10);
        g.dispose();
        return image;
    }
}
