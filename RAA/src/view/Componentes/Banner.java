package view.Componentes;

import view.Componentes.Tema;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

public class Banner extends JPanel {

    public Banner(String titulo, String subtitulo, FabricaIcone icone) {
        setOpaque(false);
        setLayout(new BorderLayout(16, 0));
        int m = Tema.MARGEM_SOMBRA;
        setBorder(new EmptyBorder(m + 24, m + 30, m + 26, m + 30));

        JLabel t = new JLabel(titulo);
        t.setFont(Tema.fonte(Font.BOLD, 28));
        t.setForeground(Tema.BRANCO);
        JLabel s = new JLabel(subtitulo);
        s.setFont(Tema.fonte(Font.PLAIN, 14));
        s.setForeground(new Color(255, 255, 255, 230));
        add(new Pilha(4).adicionar(t, 4).adicionar(s, 0), BorderLayout.CENTER);

        if (icone != null) {
            add(new IconeTranslucido(icone), BorderLayout.EAST);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int m = Tema.MARGEM_SOMBRA;
        int w = getWidth() - 2 * m;
        int h = getHeight() - 2 * m;
        for (int i = m; i >= 1; i--) {
            float t = 1f - i / (float) (m + 1);
            g2.setColor(new Color(90, 30, 140, Math.round(30 * t * t)));
            g2.fillRoundRect(m - i, m - i + 3, w + 2 * i, h + 2 * i, 28 + 2 * i, 28 + 2 * i);
        }
        g2.setPaint(new LinearGradientPaint(m, m, m + w, m + h, new float[]{0f, 0.55f, 1f},
                new Color[]{Tema.DEGRADE_1, Tema.DEGRADE_2, Tema.DEGRADE_3}));
        g2.fill(new RoundRectangle2D.Float(m, m, w, h, 28, 28));
        g2.clip(new RoundRectangle2D.Float(m, m, w, h, 28, 28));
        g2.setColor(new Color(255, 255, 255, 30));
        g2.fillOval(m + w - 230, m - 90, 300, 300);
        g2.setColor(new Color(255, 255, 255, 22));
        g2.fillOval(m + w - 90, m + h - 70, 170, 170);
        g2.fillOval(m + w / 2 - 40, m - 110, 160, 160);
        g2.dispose();
        super.paintComponent(g);
    }

    private static final class IconeTranslucido extends JComponent {
        private final FabricaIcone fabrica;

        IconeTranslucido(FabricaIcone fabrica) {
            this.fabrica = fabrica;
            Dimension d = new Dimension(78, 78);
            setPreferredSize(d);
            setMinimumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255, 255, 255, 55));
            g2.fillOval(0, 0, 77, 77);
            Icon ic = fabrica.criar(38, Color.WHITE);
            ic.paintIcon(this, g2, (78 - ic.getIconWidth()) / 2, (78 - ic.getIconHeight()) / 2);
            g2.dispose();
        }
    }
}