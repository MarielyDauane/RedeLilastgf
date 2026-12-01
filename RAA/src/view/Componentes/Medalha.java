package view.Componentes;

import util.ImagemUtil;

import javax.swing.Icon;
import javax.swing.JComponent;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

public class Medalha extends JComponent {

    private final int tamanho;
    private final Color cor1;
    private final Color cor2;
    private final FabricaIcone icone;
    private final BufferedImage foto; // null = desenha o ícone

    public Medalha(int tamanho, Color cor1, Color cor2, FabricaIcone icone) {
        this(tamanho, cor1, cor2, icone, null);
    }

    public Medalha(int tamanho, Color cor1, Color cor2, FabricaIcone icone, byte[] fotoJpeg) {
        this.tamanho = tamanho;
        this.cor1 = cor1;
        this.cor2 = cor2;
        this.icone = icone;
        BufferedImage lida = ImagemUtil.decodificar(fotoJpeg);
        this.foto = lida == null ? null : recortarEmCirculo(ImagemUtil.reduzir(lida, tamanho * 2, tamanho * 2));
        Dimension d = new Dimension(tamanho, tamanho);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    private static BufferedImage recortarEmCirculo(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage saida = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = saida.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.fill(new Ellipse2D.Float(0, 0, w, h));
        g.setComposite(AlphaComposite.SrcIn);
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return saida;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (foto != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.drawImage(foto, 0, 0, tamanho - 1, tamanho - 1, null);
            g2.dispose();
            return;
        }
        g2.setPaint(new GradientPaint(0, 0, cor1, tamanho, tamanho, cor2));
        g2.fillOval(0, 0, tamanho - 1, tamanho - 1);
        Icon ic = icone.criar(Math.round(tamanho * 0.5f), Color.WHITE);
        ic.paintIcon(this, g2, (tamanho - ic.getIconWidth()) / 2, (tamanho - ic.getIconHeight()) / 2);
        g2.dispose();
    }
}
