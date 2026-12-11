package view.Aluno;

import view.Componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import java.awt.geom.Point2D;

/**
 * Lateral das telas de login e cadastro. Em vez de uma imagem retangular com a
 * arte dentro, a marca (símbolo + nome) fica solta no centro de um fundo
 * desenhado: degradê lilás e círculos suaves. A marca é a logo original
 * (imagens/logo_original.png), com a tipografia e o nome da identidade visual.
 */
public class PainelMarca extends JPanel {

    private static final int TAMANHO_LOGO = 210;
    private static final int LARGURA_LOGO_ORIGINAL = 280;

    public PainelMarca(int largura) {
        setLayout(new GridBagLayout());
        setOpaque(false);
        setPreferredSize(new Dimension(largura, 0));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;

        BufferedImage logoOriginal = carregarLogoOriginal();

        if (logoOriginal != null) {
            add(new LogoOriginal(logoOriginal, LARGURA_LOGO_ORIGINAL), g);
        } else {
        // Sem a imagem da logo original: mantém o emblema + nome de antes
        JPanel halo = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g2 = (Graphics2D) g0.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(new Color(255, 255, 255, 70));
                g2.fill(new Ellipse2D.Double(0, 0, w, h));
                g2.setColor(new Color(255, 255, 255, 110));
                g2.fill(new Ellipse2D.Double(14, 14, w - 28, h - 28));
                g2.dispose();
                super.paintComponent(g0);
            }
        };
        halo.setOpaque(false);
        halo.setPreferredSize(new Dimension(TAMANHO_LOGO + 56, TAMANHO_LOGO + 56));
        halo.add(new LogoRedeLilas(TAMANHO_LOGO));
        add(halo, g);

        // Nome da marca
        JLabel nome = new JLabel("Rede Lilás", SwingConstants.CENTER);
        nome.setFont(Tema.fonteMarca(Font.BOLD, 40));
        nome.setForeground(Tema.PRIMARIA_ESCURA);
        g.gridy = 1;
        g.insets = new Insets(18, 0, 6, 0);
        add(nome, g);
        }

        JLabel frase = new JLabel("<html><div style='text-align:center;width:230px'>"
                + "Você não está sozinha.<br>Aqui, todas as histórias merecem ser ouvidas.</div></html>",
                SwingConstants.CENTER);
        frase.setFont(Tema.fonte(Font.PLAIN, 14));
        frase.setForeground(new Color(0x6A3FA0));
        g.gridy = 2;
        g.insets = new Insets(logoOriginal != null ? 22 : 0, 0, 0, 0);
        add(frase, g);

        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g2 = (Graphics2D) g0.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        int w = getWidth();
        int h = getHeight();

        // Fundo em degradê
        g2.setPaint(new GradientPaint(0, 0, new Color(0xF1E3FB), w, h, new Color(0xD5B3F5)));
        g2.fillRect(0, 0, w, h);

        // Brilho suave atrás da marca
        float raio = Math.max(w, h) * 0.62f;
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(w / 2f, h * 0.42f), raio,
                new float[]{0f, 1f}, new Color[]{new Color(255, 255, 255, 120), new Color(255, 255, 255, 0)}));
        g2.fillRect(0, 0, w, h);

        // Círculos translúcidos nos cantos
        g2.setColor(new Color(124, 63, 200, 34));
        g2.fill(new Ellipse2D.Double(-w * 0.45, -w * 0.30, w * 0.95, w * 0.95));
        g2.setColor(new Color(236, 112, 184, 36));
        g2.fill(new Ellipse2D.Double(w * 0.45, h - w * 0.55, w * 0.95, w * 0.95));
        g2.setColor(new Color(124, 63, 200, 26));
        g2.fill(new Ellipse2D.Double(-w * 0.25, h - w * 0.35, w * 0.6, w * 0.6));

        g2.dispose();
    }

    /** Procura imagens/logo_original.png no classpath e nas pastas usuais do projeto. */
    private BufferedImage carregarLogoOriginal() {
        String nome = "logo_original.png";
        for (String path : new String[]{"/imagens/" + nome, "/resources/" + nome, "/" + nome}) {
            try {
                URL url = getClass().getResource(path);
                if (url != null) {
                    return ImageIO.read(url);
                }
            } catch (Exception ignored) {
            }
        }
        for (String path : new String[]{"src/imagens/" + nome, "imagens/" + nome, "src/resources/" + nome, nome}) {
            try {
                File f = new File(path);
                if (f.exists()) {
                    return ImageIO.read(f);
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    /**
     * Logo original (com o nome na tipografia da marca) em um cartão arredondado com sombra suave.
     * A imagem é reduzida para o tamanho real em pixels da tela (considerando a escala do Windows,
     * 125%, 150%...), para não ser redimensionada de novo na hora de desenhar e ficar borrada.
     */
    private static class LogoOriginal extends JComponent {
        private static final int MARGEM = 14;
        private static final int RAIO = 40;

        private final BufferedImage original;
        private final int largura;
        private final int altura;

        private BufferedImage cache;
        private int cacheLargura = -1;

        LogoOriginal(BufferedImage original, int largura) {
            this.original = original;
            this.largura = largura;
            this.altura = Math.round(largura * (original.getHeight() / (float) original.getWidth()));

            Dimension d = new Dimension(largura + MARGEM * 2, altura + MARGEM * 2);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g2 = (Graphics2D) g0.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Sombra suave (desenho vetorial, acompanha a escala normalmente)
            for (int i = 1; i <= 7; i++) {
                g2.setColor(new Color(76, 29, 109, 9));
                g2.fill(new RoundRectangle2D.Double(MARGEM - i, MARGEM - i + 4,
                        largura + i * 2, altura + i * 2, RAIO + i * 2, RAIO + i * 2));
            }

            // Logo desenhada em pixels reais da tela, 1 pixel da imagem = 1 pixel do monitor
            java.awt.geom.AffineTransform at = g2.getTransform();
            double escala = at.getScaleX() > 0 ? at.getScaleX() : 1.0;
            int pw = (int) Math.round(largura * escala);
            int ph = (int) Math.round(altura * escala);
            if (cache == null || cacheLargura != pw) {
                cache = reduzir(original, pw, ph);
                cacheLargura = pw;
            }

            g2.setTransform(new java.awt.geom.AffineTransform());
            double x = Math.round(at.getTranslateX() + MARGEM * escala);
            double y = Math.round(at.getTranslateY() + MARGEM * escala);
            g2.setPaint(new java.awt.TexturePaint(cache, new Rectangle2D.Double(x, y, pw, ph)));
            g2.fill(new RoundRectangle2D.Double(x, y, pw, ph, RAIO * escala, RAIO * escala));
            g2.dispose();
        }

        /** Reduz em etapas (metade por vez) e termina com bicúbica: bem mais nítido que reduzir de uma vez. */
        private static BufferedImage reduzir(BufferedImage origem, int w, int h) {
            BufferedImage atual = origem;
            int cw = origem.getWidth();
            int ch = origem.getHeight();
            while (cw / 2 >= w && ch / 2 >= h) {
                cw /= 2;
                ch /= 2;
                atual = passo(atual, cw, ch);
            }
            return passo(atual, w, h);
        }

        private static BufferedImage passo(BufferedImage origem, int w, int h) {
            BufferedImage destino = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D gi = destino.createGraphics();
            gi.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            gi.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            gi.drawImage(origem, 0, 0, w, h, null);
            gi.dispose();
            return destino;
        }
    }
}
