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
import java.io.IOException;
import java.net.URL;

public class LogoRedeLilas extends JComponent {
    private static final String ARQUIVO = "logo_original.png";

    private final BufferedImage imagemLogo = carregarLogo();
    private final int tamanho;

    public LogoRedeLilas(int tamanho) {
        this.tamanho = tamanho;
        Dimension d = new Dimension(tamanho, tamanho);
        setPreferredSize(d);
        setMaximumSize(d);
        setMinimumSize(d);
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

    /** Carrega a única logo do sistema. Devolve null se o arquivo não for encontrado. */
    static BufferedImage carregarLogo() {
        try {
            URL url = LogoRedeLilas.class.getResource("/imagens/" + ARQUIVO);
            if (url != null) {
                return ImageIO.read(url);
            }
            for (String path : new String[]{"src/imagens/" + ARQUIVO, "imagens/" + ARQUIVO}) {
                File f = new File(path);
                if (f.exists()) {
                    return ImageIO.read(f);
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao carregar a logo: " + e.getMessage());
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        Shape circulo = new Ellipse2D.Double(1, 1, tamanho - 2, tamanho - 2);
        g2.setColor(new Color(237, 222, 252));
        g2.fill(circulo);

        if (imagemLogo != null) {
            // Recorta só o desenho redondo, deixando de fora o texto "Rede Lilás".
            int sx = (int) (imagemLogo.getWidth() * 0.152);
            int sy = (int) (imagemLogo.getHeight() * 0.075);
            int lado = (int) (imagemLogo.getWidth() * 0.714);
            Image recorte = imagemLogo.getSubimage(sx, sy, lado, lado)
                    .getScaledInstance(tamanho * 2, tamanho * 2, Image.SCALE_SMOOTH);
            g2.setClip(circulo);
            g2.drawImage(recorte, 1, 1, tamanho - 2, tamanho - 2, this);
            g2.setClip(null);
        }

        g2.setColor(new Color(216, 180, 254));
        g2.setStroke(new BasicStroke(1.8f));
        g2.draw(circulo);
        g2.dispose();
    }
}
