package pavlov24.imagelab;

import pavlov24.imagelab.ui.ImageLabFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class ImageLabApp {
    private ImageLabApp() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Если системная тема недоступна, оставляем стандартный стиль Swing.
            }
            new ImageLabFrame().setVisible(true);
        });
    }
}
