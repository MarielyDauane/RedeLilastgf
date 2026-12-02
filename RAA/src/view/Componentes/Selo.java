package view.Componentes;

import view.Componentes.Tema;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class Selo extends JLabel {

    private final Color cor;

    public Selo(String texto, Color cor) {
        super(texto);
        this.cor = cor;
        setOpaque(false);
        setForeground(cor);
        setFont(Tema.fonte(Font.BOLD, 12));
        setBorder(new EmptyBorder(4, 12, 4, 12));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 34));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
