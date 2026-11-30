package view.Aluno;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;

public class LogoRedeLilas extends JComponent {

    private BufferedImage imagemLogo;
    private final int tamanho;

    public LogoRedeLilas(int tamanho) {
        this.tamanho = tamanho;
        setPreferredSize(new Dimension(tamanho, tamanho));
        setMaximumSize(new Dimension(tamanho, tamanho));
        setMinimumSize(new Dimension(tamanho, tamanho));
        carregarImagem();
    }

    private void carregarImagem() {
        String[] extensoes = {".png", ".jpg", ".jpeg"};


        for (String ext : extensoes) {
            String[] caminhosClasspath = {
                    "/imagens/logo" + ext,
                    "/resources/logo" + ext,
                    "/logo" + ext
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
        }


        for (String ext : extensoes) {
            String[] caminhosArquivo = {
                    "src/imagens/LOGOREDELILAS" + ext,
                    "imagens/LOGOREDELILAS" + ext,
                    "src/resources/LOGOREDELILAS" + ext,
                    "LOGOREDELILAS" + ext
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


        File[] pastas = {new File("src/imagens"), new File("imagens")};
        for (File pasta : pastas) {
            if (pasta.exists() && pasta.isDirectory()) {
                File[] arquivos = pasta.listFiles((dir, name) -> {
                    String n = name.toLowerCase();
                    return n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg");
                });
                if (arquivos != null && arquivos.length > 0) {
                    try {
                        imagemLogo = ImageIO.read(arquivos[0]);
                        return;
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int pad = 2;
        int d = tamanho - (pad * 2);
        Ellipse2D.Double circulo = new Ellipse2D.Double(pad, pad, d, d);

        g2.setColor(new Color(237, 226, 252));
        g2.fill(circulo);

        if (imagemLogo != null) {
            g2.setClip(circulo);
            g2.drawImage(imagemLogo, pad, pad, d, d, null);
            g2.setClip(null);
        } else {
            g2.setColor(new Color(124, 58, 237));
            g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(16, tamanho / 3)));
            FontMetrics fm = g2.getFontMetrics();
            String sigla = "RL";
            int x = (tamanho - fm.stringWidth(sigla)) / 2;
            int y = (tamanho + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(sigla, x, y);
        }

        g2.setColor(new Color(216, 180, 254));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(circulo);
        g2.dispose();
    }
}