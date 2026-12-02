package view.Aluno;

import view.Componentes.Tema;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;

public class LogoRedeLilas extends JComponent {

    public enum Tipo {
        CIRCULAR,
        VERTICAL,
        HORIZONTAL
    }

    private BufferedImage imagemLogo;
    private final int largura;
    private final int altura;
    private final Tipo tipo;

    public LogoRedeLilas(int tamanho) {
        this(tamanho, tamanho, Tipo.CIRCULAR);
    }

    public LogoRedeLilas(int largura, int altura, boolean circular) {
        this(largura, altura, circular ? Tipo.CIRCULAR : Tipo.VERTICAL);
    }

    public LogoRedeLilas(int largura, int altura, Tipo tipo) {
        this.largura = largura;
        this.altura = altura;
        this.tipo = tipo;
        setPreferredSize(new Dimension(largura, altura));
        setMaximumSize(new Dimension(largura, altura));
        setMinimumSize(new Dimension(largura, altura));
        carregarImagem();
    }

    public static JPanel criarBannerHorizontal(String titulo, String subtitulo, Icon icone) {
        JPanel banner = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int m = Tema.MARGEM_SOMBRA;
                int w = getWidth() - m * 2;
                int h = getHeight() - m;

                g2.setColor(new Color(124, 58, 237, 30));
                g2.fill(new RoundRectangle2D.Double(m, m + 3, w, h, 24, 24));

                GradientPaint grad = new GradientPaint(
                        m, 0, new Color(114, 46, 209),
                        w, h, new Color(236, 112, 184)
                );
                g2.setPaint(grad);
                g2.fill(new RoundRectangle2D.Double(m, 0, w, h, 24, 24));

                g2.setClip(new RoundRectangle2D.Double(m, 0, w, h, 24, 24));
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillOval((int) (w * 0.44), -55, 170, 170);
                g2.fillOval((int) (w * 0.68), -25, 240, 240);
                g2.setClip(null);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(20, 28, 20, 28));
        banner.setPreferredSize(new Dimension(0, 118));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        // Esquerda: Título e subtítulo
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Tema.fonte(Font.BOLD, 25));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(Tema.fonte(Font.PLAIN, 13));
        lblSub.setForeground(new Color(248, 240, 255));
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        textos.add(Box.createVerticalGlue());
        textos.add(lblTitulo);
        textos.add(Box.createVerticalStrut(4));
        textos.add(lblSub);
        textos.add(Box.createVerticalGlue());

        banner.add(textos, BorderLayout.CENTER);

        // Direita: Ícone circular translúcido exclusivo de cada tela
        if (icone != null) {
            JPanel badgeIcone = new JPanel(new GridBagLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(255, 255, 255, 45));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            badgeIcone.setOpaque(false);
            badgeIcone.setPreferredSize(new Dimension(56, 56));
            badgeIcone.setMaximumSize(new Dimension(56, 56));
            badgeIcone.setMinimumSize(new Dimension(56, 56));
            badgeIcone.add(new JLabel(icone));

            JPanel direita = new JPanel(new GridBagLayout());
            direita.setOpaque(false);
            direita.add(badgeIcone);
            banner.add(direita, BorderLayout.EAST);
        }

        return banner;
    }

    private void carregarImagem() {
        String[] arquivosAlvo = switch (tipo) {
            case CIRCULAR -> new String[]{"LOGOREDELILAS.png", "logo.png"};
            case VERTICAL -> new String[]{"logo banner vertical.png", "LOGOREDELILAS.png"};
            case HORIZONTAL -> new String[]{"Logo banner horinzontal.png", "LOGOREDELILAS.png"};
        };

        for (String nomeArquivo : arquivosAlvo) {
            String[] caminhosClasspath = {
                    "/imagens/" + nomeArquivo,
                    "/resources/" + nomeArquivo,
                    "/" + nomeArquivo
            };
            for (String path : caminhosClasspath) {
                try {
                    URL url = getClass().getResource(path);
                    if (url != null) {
                        imagemLogo = ImageIO.read(url);
                        return;
                    }
                } catch (Exception ignored) {
                }
            }

            String[] caminhosArquivo = {
                    "src/imagens/" + nomeArquivo,
                    "imagens/" + nomeArquivo,
                    "src/resources/" + nomeArquivo,
                    nomeArquivo
            };
            for (String path : caminhosArquivo) {
                try {
                    File f = new File(path);
                    if (f.exists()) {
                        imagemLogo = ImageIO.read(f);
                        return;
                    }
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        boolean ehCircular = (tipo == Tipo.CIRCULAR);
        Shape recorte = ehCircular
                ? new Ellipse2D.Double(1, 1, largura - 2, altura - 2)
                : new RoundRectangle2D.Double(0, 0, largura, altura, 20, 20);

        if (tipo != Tipo.HORIZONTAL) {
            g2.setColor(new Color(237, 222, 252));
            g2.fill(recorte);
        }

        if (imagemLogo != null) {
            g2.setClip(recorte);
            if (ehCircular) {
                int lado = Math.min(imagemLogo.getWidth(), (int) (imagemLogo.getHeight() * 0.72));
                int sx = (imagemLogo.getWidth() - lado) / 2;
                int sy = (int) (imagemLogo.getHeight() * 0.04);
                g2.drawImage(imagemLogo, 1, 1, largura - 1, altura - 1, sx, sy, sx + lado, sy + lado, null);
            } else {
                double escalaX = (double) largura / imagemLogo.getWidth();
                double escalaY = (double) altura / imagemLogo.getHeight();
                double escala = Math.min(escalaX, escalaY);
                int w = (int) Math.round(imagemLogo.getWidth() * escala);
                int h = (int) Math.round(imagemLogo.getHeight() * escala);
                int x = (largura - w) / 2;
                int y = (altura - h) / 2;
                g2.drawImage(imagemLogo, x, y, w, h, null);
            }
            g2.setClip(null);
        } else {
            g2.setColor(tipo == Tipo.HORIZONTAL ? Color.WHITE : new Color(124, 58, 237));
            g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(15, largura / 3)));
            FontMetrics fm = g2.getFontMetrics();
            String sigla = "RL";
            int x = (largura - fm.stringWidth(sigla)) / 2;
            int y = (altura + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(sigla, x, y);
        }

        if (ehCircular) {
            g2.setColor(new Color(216, 180, 254));
            g2.setStroke(new BasicStroke(1.8f));
            g2.draw(recorte);
        }
        g2.dispose();
    }
}