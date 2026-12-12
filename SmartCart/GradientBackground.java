

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

public class GradientBackground extends JPanel {

    public GradientBackground(LayoutManager layout) {
        super(layout);

        setOpaque(true);
        setBackground(new Color(15, 16, 20));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
        );

        int w = getWidth();
        int h = getHeight();

        // 1. Dark gradient background
        GradientPaint background = new GradientPaint(
                0, 0,
                new Color(27, 29, 35),
                w, h,
                new Color(10, 11, 15)
        );

        g2.setPaint(background);
        g2.fillRect(0, 0, w, h);

        // 2. Orange glow on the right
        GradientPaint orangeGlow = new GradientPaint(
                w / 2, 0,
                new Color(255, 110, 20, 0),
                w, h,
                new Color(255, 110, 20, 35)
        );

        g2.setPaint(orangeGlow);
        g2.fillRect(0, 0, w, h);

        // 3. Orange wave at the bottom
        Path2D wave = new Path2D.Float();

        wave.moveTo(0, h * 0.85);
        wave.curveTo(
                w * 0.25, h * 0.65,
                w * 0.55, h * 1.05,
                w, h * 0.72
        );

        wave.lineTo(w, h);
        wave.lineTo(0, h);
        wave.closePath();

        GradientPaint waveGradient = new GradientPaint(
                0, h * 0.70f,
                new Color(255, 115, 25, 10),
                w, h,
                new Color(255, 115, 25, 75)
        );

        g2.setPaint(waveGradient);
        g2.fill(wave);

        // 4. Thin glowing orange curves
        g2.setStroke(new BasicStroke(
                2.0f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.setColor(new Color(255, 119, 30, 100));

        Path2D curve1 = new Path2D.Float();

        curve1.moveTo(0, h * 0.80);
        curve1.curveTo(
                w * 0.30, h * 0.60,
                w * 0.65, h * 0.95,
                w, h * 0.68
        );

        g2.draw(curve1);

        // 5. Another subtle orange curve
        g2.setColor(new Color(255, 119, 30, 45));

        Path2D curve2 = new Path2D.Float();

        curve2.moveTo(0, h * 0.90);
        curve2.curveTo(
                w * 0.35, h * 0.70,
                w * 0.70, h * 1.05,
                w, h * 0.80
        );

        g2.draw(curve2);

        g2.dispose();
    }
}

    

