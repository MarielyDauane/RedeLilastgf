package view.Componentes;

import model.Mensagem;
import view.Componentes.Tema;

import util.ImagemUtil;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class LinhaMensagem extends JComponent {

    private static final int PAD_H = 15;
    private static final int PAD_V = 10;
    private static final int RAIO = 20;
    private static final int IMAGEM_MAXIMA = 300;
    private static final DateTimeFormatter SO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final String autor;
    private final String texto;
    private final String hora;
    private final boolean minha;
    private final BufferedImage imagemOriginal;

    private final Font fonteNome = Tema.fonte(Font.BOLD, 12);
    private final Font fonteTexto = Tema.fonte(Font.PLAIN, 14);
    private final Font fonteHora = Tema.fonte(Font.PLAIN, 11);

    private int larguraReferencia = 640;
    private int larguraCalculada = -1;
    private List<String> linhas = new ArrayList<>();
    private int larguraBalao;
    private int alturaBalao;
    private BufferedImage imagemEscalada;
    private final Rectangle areaImagem = new Rectangle();

    public LinhaMensagem(Mensagem m, boolean minha) {
        this.autor = m.getNomeAutor();
        this.texto = m.getTexto();
        this.minha = minha;
        this.imagemOriginal = m.temImagem() ? ImagemUtil.decodificar(m.getImagem()) : null;
        this.hora = m.getDataEnvio().toLocalDate().equals(LocalDate.now())
                ? m.getDataEnvio().format(SO_HORA) : m.getDataEnvio().format(DATA_HORA);
        setOpaque(false);
        if (imagemOriginal != null) {
            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (areaImagem.contains(e.getPoint())) {
                        VisualizadorImagem.mostrar(LinhaMensagem.this, imagemOriginal);
                    }
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    setCursor(Cursor.getPredefinedCursor(
                            areaImagem.contains(e.getPoint()) ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }
    }

    private void calcular(int disponivel) {
        if (disponivel == larguraCalculada) {
            return;
        }
        larguraCalculada = disponivel;
        FontMetrics fmTexto = getFontMetrics(fonteTexto);
        FontMetrics fmNome = getFontMetrics(fonteNome);
        FontMetrics fmHora = getFontMetrics(fonteHora);

        int maxBalao = Math.max(180, (int) (disponivel * 0.72));
        boolean soImagem = imagemOriginal != null && texto.isBlank();
        linhas = soImagem ? new ArrayList<>() : quebrar(texto, fmTexto, maxBalao - 2 * PAD_H);
        int alturaImagem = 0;
        int larguraImagem = 0;
        if (imagemOriginal != null) {
            int limite = Math.min(IMAGEM_MAXIMA, maxBalao - 2 * PAD_H);
            imagemEscalada = ImagemUtil.arredondar(ImagemUtil.caber(imagemOriginal, limite, limite), 14);
            larguraImagem = imagemEscalada.getWidth();
            alturaImagem = imagemEscalada.getHeight();
        }
        int maisLarga = Math.max(fmHora.stringWidth(hora), larguraImagem);
        for (String l : linhas) {
            maisLarga = Math.max(maisLarga, fmTexto.stringWidth(l));
        }
        if (!minha) {
            maisLarga = Math.max(maisLarga, fmNome.stringWidth(autor));
        }
        larguraBalao = maisLarga + 2 * PAD_H;
        alturaBalao = PAD_V + (minha ? 0 : fmNome.getHeight() + 2)
                + (alturaImagem > 0 ? alturaImagem + 4 : 0)
                + linhas.size() * fmTexto.getHeight() + 2 + fmHora.getHeight() + PAD_V - 2;
    }

    private static List<String> quebrar(String texto, FontMetrics fm, int maximo) {
        List<String> saida = new ArrayList<>();
        for (String paragrafo : texto.split("\n", -1)) {
            StringBuilder atual = new StringBuilder();
            for (String palavra : paragrafo.split(" ", -1)) {
                String tentativa = atual.length() == 0 ? palavra : atual + " " + palavra;
                if (fm.stringWidth(tentativa) <= maximo) {
                    atual = new StringBuilder(tentativa);
                    continue;
                }
                if (atual.length() > 0) {
                    saida.add(atual.toString());
                    atual = new StringBuilder();
                }
                String resto = palavra;
                while (fm.stringWidth(resto) > maximo && resto.length() > 1) {
                    int corte = 1;
                    while (corte < resto.length() && fm.stringWidth(resto.substring(0, corte + 1)) <= maximo) {
                        corte++;
                    }
                    saida.add(resto.substring(0, corte));
                    resto = resto.substring(corte);
                }
                atual = new StringBuilder(resto);
            }
            saida.add(atual.toString());
        }
        return saida;
    }

    @Override
    public void setBounds(int x, int y, int w, int h) {
        super.setBounds(x, y, w, h);
        if (w > 0 && w != larguraReferencia) {
            larguraReferencia = w;
            SwingUtilities.invokeLater(() -> {
                revalidate();
                repaint();
            });
        }
    }

    @Override
    public Dimension getPreferredSize() {
        calcular(larguraReferencia);
        return new Dimension(100, alturaBalao + 2);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(60, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        calcular(getWidth());

        int x = minha ? getWidth() - larguraBalao - 6 : 6;
        int y = 1;
        g2.setColor(minha ? Tema.PRIMARIA : Tema.FUNDO_SUAVE);
        g2.fillRoundRect(x, y, larguraBalao, alturaBalao, RAIO, RAIO);
        if (!minha) {
            g2.setColor(Tema.BORDA);
            g2.drawRoundRect(x, y, larguraBalao - 1, alturaBalao - 1, RAIO, RAIO);
        }

        int cursor = y + PAD_V;
        if (!minha) {
            g2.setFont(fonteNome);
            g2.setColor(Tema.ACENTO_ESCURO);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(autor, x + PAD_H, cursor + fm.getAscent());
            cursor += fm.getHeight() + 2;
        }
        areaImagem.setBounds(0, 0, 0, 0);
        if (imagemEscalada != null) {
            int iw = imagemEscalada.getWidth();
            int ih = imagemEscalada.getHeight();
            g2.drawImage(imagemEscalada, x + PAD_H, cursor, null);
            areaImagem.setBounds(x + PAD_H, cursor, iw, ih);
            cursor += ih + 4;
        }
        g2.setFont(fonteTexto);
        g2.setColor(minha ? Tema.BRANCO : Tema.TEXTO);
        FontMetrics fmt = g2.getFontMetrics();
        for (String linha : linhas) {
            g2.drawString(linha, x + PAD_H, cursor + fmt.getAscent());
            cursor += fmt.getHeight();
        }
        g2.setFont(fonteHora);
        g2.setColor(minha ? new Color(255, 255, 255, 190) : Tema.TEXTO_SUAVE);
        FontMetrics fmh = g2.getFontMetrics();
        g2.drawString(hora, x + larguraBalao - PAD_H - fmh.stringWidth(hora), cursor + 2 + fmh.getAscent());
        g2.dispose();
    }
}
