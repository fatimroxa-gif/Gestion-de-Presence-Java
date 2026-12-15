package presences.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;

/** Emblème vectoriel de l'application : livre ouvert et toque académique. */
final class LogoEcole extends JComponent {
    private final int taille;

    LogoEcole(int taille) {
        this.taille = taille;
        setPreferredSize(new Dimension(taille, taille));
        setMinimumSize(new Dimension(taille, taille));
        setMaximumSize(new Dimension(taille, taille));
        setOpaque(false);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(taille / 100.0, taille / 100.0);
        g.setColor(new Color(255, 255, 255, 32));
        g.fillOval(2, 2, 96, 96);
        g.setColor(new Color(255, 255, 255, 175));
        g.setStroke(new BasicStroke(2f));
        g.drawOval(5, 5, 90, 90);
        g.setColor(new Color(15, 39, 68));
        g.fillOval(10, 10, 80, 80);

        Path2D page = new Path2D.Float();
        page.moveTo(22, 51); page.quadTo(34, 45, 49, 53); page.lineTo(49, 72);
        page.quadTo(35, 65, 22, 70); page.closePath();
        g.setColor(new Color(248, 250, 252)); g.fill(page);
        page.reset();
        page.moveTo(51, 53); page.quadTo(66, 45, 78, 51); page.lineTo(78, 70);
        page.quadTo(65, 65, 51, 72); page.closePath();
        g.fill(page);
        g.setColor(new Color(96, 165, 250));
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(50, 54, 50, 73);
        g.drawLine(28, 57, 41, 59);
        g.drawLine(59, 59, 72, 57);

        Path2D toque = new Path2D.Float();
        toque.moveTo(18, 38); toque.lineTo(50, 25); toque.lineTo(82, 38);
        toque.lineTo(50, 51); toque.closePath();
        g.setColor(new Color(96, 165, 250)); g.fill(toque);
        g.setColor(new Color(191, 219, 254));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(30, 43, 30, 52);
        g.draw(new QuadCurve2D.Float(30, 52, 50, 62, 70, 52));
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(78, 39, 78, 53);
        g.fillOval(75, 51, 6, 6);
        g.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g.setColor(new Color(219, 234, 254));
        FontMetrics metriques = g.getFontMetrics();
        g.drawString("UJSL", (100 - metriques.stringWidth("UJSL")) / 2f, 85);
        g.dispose();
    }
}
