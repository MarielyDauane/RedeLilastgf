package util;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;


public final class ImagemUtil {

    private static final long ARQUIVO_MAXIMO = 15L * 1024 * 1024;
    private static final int LADO_FOTO = 256;
    private static final int LADO_CHAT = 1024;

    private ImagemUtil() { }

    public static byte[] prepararFoto(File arquivo) {
        BufferedImage img = ler(arquivo);
        int lado = Math.min(img.getWidth(), img.getHeight());
        BufferedImage quadrada = img.getSubimage((img.getWidth() - lado) / 2, (img.getHeight() - lado) / 2, lado, lado);
        BufferedImage resultado = lado > LADO_FOTO ? reduzir(quadrada, LADO_FOTO, LADO_FOTO) : sobreFundoBranco(quadrada);
        return jpeg(resultado, 0.88f);
    }

    public static byte[] prepararImagemChat(File arquivo) {
        BufferedImage img = ler(arquivo);
        int maior = Math.max(img.getWidth(), img.getHeight());
        if (maior > LADO_CHAT) {
            float f = (float) LADO_CHAT / maior;
            img = reduzir(img, Math.max(1, Math.round(img.getWidth() * f)), Math.max(1, Math.round(img.getHeight() * f)));
        } else {
            img = sobreFundoBranco(img);
        }
        return jpeg(img, 0.82f);
    }

    /** Lê os bytes guardados no banco. Devolve null se estiverem vazios ou corrompidos. */
    public static BufferedImage decodificar(byte[] dados) {
        if (dados == null || dados.length == 0) {
            return null;
        }
        try {
            return ImageIO.read(new ByteArrayInputStream(dados));
        } catch (IOException e) {
            return null;
        }
    }

    public static BufferedImage caber(BufferedImage img, int larguraMax, int alturaMax) {
        float f = Math.min(1f, Math.min((float) larguraMax / img.getWidth(), (float) alturaMax / img.getHeight()));
        if (f >= 1f) {
            return img;
        }
        return reduzir(img, Math.max(1, Math.round(img.getWidth() * f)), Math.max(1, Math.round(img.getHeight() * f)));
    }

    public static BufferedImage arredondar(BufferedImage img, int arco) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage saida = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = saida.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.fill(new RoundRectangle2D.Float(0, 0, w, h, arco, arco));
        g.setComposite(AlphaComposite.SrcIn);
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return saida;
    }

    public static BufferedImage reduzir(BufferedImage origem, int w, int h) {
        BufferedImage atual = origem;
        while (atual.getWidth() / 2 >= w && atual.getHeight() / 2 >= h) {
            atual = desenhar(atual, atual.getWidth() / 2, atual.getHeight() / 2);
        }
        return desenhar(atual, w, h);
    }

    private static BufferedImage desenhar(BufferedImage img, int w, int h) {
        BufferedImage saida = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = saida.createGraphics();
        g.setColor(Color.WHITE); // PNG com transparência vira fundo branco no JPEG
        g.fillRect(0, 0, w, h);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(img, 0, 0, w, h, null);
        g.dispose();
        return saida;
    }

    private static BufferedImage sobreFundoBranco(BufferedImage img) {
        return desenhar(img, img.getWidth(), img.getHeight());
    }

    private static BufferedImage ler(File arquivo) {
        if (arquivo == null || !arquivo.isFile()) {
            throw new IllegalArgumentException("Não foi possível abrir o arquivo escolhido.");
        }
        if (arquivo.length() > ARQUIVO_MAXIMO) {
            throw new IllegalArgumentException("A imagem é muito grande. Escolha uma de até 15 MB.");
        }
        try {
            BufferedImage img = ImageIO.read(arquivo);
            if (img == null) {
                throw new IllegalArgumentException("Esse arquivo não é uma imagem válida (use JPG, PNG, GIF ou BMP).");
            }
            return img;
        } catch (IOException e) {
            throw new IllegalArgumentException("Não foi possível ler a imagem escolhida.");
        }
    }

    private static byte[] jpeg(BufferedImage img, float qualidade) {
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             ImageOutputStream saida = ImageIO.createImageOutputStream(bytes)) {
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(qualidade);
            writer.setOutput(saida);
            writer.write(null, new IIOImage(img, null, null), param);
            writer.dispose();
            saida.flush();
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new IllegalArgumentException("Não foi possível processar a imagem.");
        }
    }
}
