package view.Componentes;

import view.Componentes.Tema;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class CartaoArredondado extends JPanel {
    private final Color fundo;
    private final Color borda;
    private final int raio;
    private final int margem;

    public CartaoArredondado(Color fundo, Color borda, int raio) {
        this(fundo, borda, raio, false);
    }

    public CartaoArredondado(Color fundo, Color borda, int raio, boolean sombra) {
        this.fundo = fundo;
        this.borda = borda;
        this.raio = raio;
        this.margem = sombra ? Tema.MARGEM_SOMBRA : 0;
        setOpaque(false);
        setPreenchimento(16, 18);
    }

    public void setPreenchimento(int vertical, int horizontal) {
        int extra = margem > 0 ? 4 : 0;
        setBorder(new EmptyBorder(margem + vertical, margem + horizontal,
                margem + vertical + extra, margem + horizontal));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 2 * margem;
        int h = getHeight() - 2 * margem;
        if (margem > 0) {
            for (int i = margem; i >= 1; i--) {
                float t = 1f - i / (float) (margem + 1);
                g2.setColor(new Color(60, 20, 110, Math.round(26 * t * t)));
                g2.fillRoundRect(margem - i, margem - 2 - i + 3, w + 2 * i, h + 2 * i, raio + 2 * i, raio + 2 * i);
            }
        }
        g2.setColor(fundo);
        g2.fillRoundRect(margem, margem - 2 * Math.min(margem, 1), w - 1, h - 1, raio, raio);
        if (borda != null) {
            g2.setColor(borda);
            g2.drawRoundRect(margem, margem - 2 * Math.min(margem, 1), w - 1, h - 1, raio, raio);
        }
        g2.dispose();
    }
}
