package pavlov24.imagelab.ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

final class ImagePreview extends JPanel {
    private BufferedImage image;
    ImagePreview() { setPreferredSize(new Dimension(420, 360)); setBackground(new Color(235, 239, 245)); }
    void setImage(BufferedImage image) { this.image=image; repaint(); }
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (image==null) return;
        Graphics2D g=(Graphics2D)graphics.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double scale=Math.min((getWidth()-24)/(double)image.getWidth(),(getHeight()-24)/(double)image.getHeight());
        int w=Math.max(1,(int)(image.getWidth()*scale)),h=Math.max(1,(int)(image.getHeight()*scale));
        g.drawImage(image,(getWidth()-w)/2,(getHeight()-h)/2,w,h,null);g.dispose();
    }
}
