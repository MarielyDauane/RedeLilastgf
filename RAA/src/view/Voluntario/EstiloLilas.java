package view.Voluntario;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

// Peças visuais compartilhadas pelas telas do voluntário (banner, card, botões, campos).
// Assim o visual muda em um lugar só.
public final class EstiloLilas {

    public static final Color FUNDO = new Color(242, 234, 251);
    public static final Color ROXO_ESCURO = new Color(59, 13, 96);
    public static final Color ROXO = new Color(109, 40, 217);
    public static final Color ROSA = new Color(202, 56, 170);
    public static final Color TEXTO = new Color(55, 45, 70);
    public static final Color TEXTO_SEC = new Color(115, 95, 135);
    public static final Color BORDA = new Color(220, 203, 240);

    public static final int ICONE_PESSOA = 0;
    public static final int ICONE_MAIS = 1;
    public static final int ICONE_BALAO = 2;
    public static final int ICONE_GRUPO = 3;

    private static final int SOMBRA = 7;

    private EstiloLilas() {
    }

    public static Font fonte(int estilo, int tamanho) {
        return new Font("Segoe UI", estilo, tamanho);
    }

    // ------------------------------------------------------------------
    // Lista vertical: a coluna onde as telas empilham banner, cards etc.
    // ------------------------------------------------------------------
    public static ListaVertical listaVertical() {
        return new ListaVertical();
    }

    public static class ListaVertical extends JPanel implements Scrollable {
        private int ultimaLargura = -1;

        public ListaVertical() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
        }

        @Override
        protected void addImpl(Component comp, Object constraints, int index) {
            if (comp instanceof JComponent) {
                ((JComponent) comp).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            ultimaLargura = -1;
            super.addImpl(comp, constraints, index);
        }

        // Textos que quebram linha só sabem a altura certa depois que a largura é definida.
        // Por isso, quando a largura muda (ou entra conteúdo novo), calcula o layout mais uma vez.
        @Override
        public void doLayout() {
            super.doLayout();
            if (getWidth() > 0 && getWidth() != ultimaLargura) {
                ultimaLargura = getWidth();
                SwingUtilities.invokeLater(this::revalidate);
            }
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) {
            return 80;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    // Rolagem sem borda, no fundo lilás
    public static JScrollPane rolagem(JComponent conteudo) {
        JScrollPane scroll = new JScrollPane(conteudo);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    // Painel de uma tela: fundo lilás, com a coluna rolável dentro
    public static JPanel tela(ListaVertical conteudo) {
        conteudo.setBorder(new EmptyBorder(24, 28, 20, 28));

        JPanel tela = new JPanel(new BorderLayout());
        tela.setBackground(FUNDO);
        tela.add(rolagem(conteudo), BorderLayout.CENTER);
        return tela;
    }

    // Linha de componentes lado a lado (ex.: cards de números)
    public static JPanel grade(int colunas, int espaco) {
        JPanel grade = new JPanel(new GridLayout(1, colunas, espaco, 0)) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        grade.setOpaque(false);
        return grade;
    }

    // ------------------------------------------------------------------
    // Banner roxo com degradê rosa
    // ------------------------------------------------------------------
    public static JPanel banner(String titulo, String subtitulo, int icone) {
        return new Banner(titulo, subtitulo, icone);
    }

    private static class Banner extends JPanel {
        Banner(String titulo, String subtitulo, int icone) {
            setOpaque(false);
            setLayout(new BorderLayout(16, 0));
            setBorder(new EmptyBorder(22, 28, 22 + 8, 24));

            JLabel lblTitulo = new JLabel(titulo);
            lblTitulo.setFont(fonte(Font.BOLD, 26));
            lblTitulo.setForeground(Color.WHITE);

            JLabel lblSub = new JLabel(subtitulo);
            lblSub.setFont(fonte(Font.PLAIN, 13));
            lblSub.setForeground(new Color(255, 255, 255, 230));

            JPanel textos = new JPanel();
            textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
            textos.setOpaque(false);
            textos.add(lblTitulo);
            textos.add(Box.createVerticalStrut(4));
            textos.add(lblSub);

            add(textos, BorderLayout.CENTER);
            add(new IconeBanner(icone), BorderLayout.EAST);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight() - 8;

            // faixa clara logo abaixo do banner
            g2.setColor(new Color(226, 211, 246));
            g2.fill(new RoundRectangle2D.Float(10, 8, w - 20, h, 28, 28));

            Shape forma = new RoundRectangle2D.Float(0, 0, w, h, 28, 28);
            g2.setPaint(new GradientPaint(0, 0, new Color(109, 40, 217), w, 0, new Color(224, 94, 187)));
            g2.fill(forma);

            // círculos decorativos
            g2.setClip(forma);
            g2.setColor(new Color(255, 255, 255, 26));
            g2.fillOval((int) (w * 0.52), -h, h * 2, h * 2);
            g2.setColor(new Color(255, 255, 255, 22));
            g2.fillOval((int) (w * 0.80), (int) (h * 0.2), (int) (h * 1.6), (int) (h * 1.6));

            g2.dispose();
        }
    }

    // Bolinha translúcida com um desenho simples dentro
    private static class IconeBanner extends JComponent {
        private final int tipo;

        IconeBanner(int tipo) {
            this.tipo = tipo;
            setPreferredSize(new Dimension(58, 58));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int t = 54;
            int x0 = 2;
            int y0 = 0;
            g2.setColor(new Color(255, 255, 255, 70));
            g2.fillOval(x0, y0, t, t);

            g2.setColor(Color.WHITE);
            int cx = x0 + t / 2;
            int cy = y0 + t / 2;

            if (tipo == ICONE_MAIS) {
                g2.fillRoundRect(cx - 11, cy - 2, 22, 4, 4, 4);
                g2.fillRoundRect(cx - 2, cy - 11, 4, 22, 4, 4);
            } else if (tipo == ICONE_BALAO) {
                g2.fillRoundRect(cx - 13, cy - 11, 26, 18, 8, 8);
                int[] px = {cx - 7, cx - 7, cx};
                int[] py = {cy + 5, cy + 14, cy + 6};
                g2.fillPolygon(px, py, 3);
            } else if (tipo == ICONE_GRUPO) {
                g2.fillOval(cx - 17, cy - 9, 10, 10);
                g2.fillArc(cx - 21, cy + 3, 18, 14, 0, 180);
                g2.fillOval(cx + 7, cy - 9, 10, 10);
                g2.fillArc(cx + 3, cy + 3, 18, 14, 0, 180);
                g2.fillOval(cx - 6, cy - 14, 12, 12);
                g2.fillArc(cx - 11, cy + 1, 22, 17, 0, 180);
            } else {
                g2.fillOval(cx - 6, cy - 14, 12, 12);
                g2.fillArc(cx - 12, cy + 1, 24, 18, 0, 180);
            }
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------
    // Card branco com sombra
    // ------------------------------------------------------------------
    public static JPanel card(int margem) {
        return new Card(margem);
    }

    private static class Card extends JPanel {
        Card(int margem) {
            setOpaque(false);
            setLayout(new BorderLayout(0, 10));
            setBorder(new EmptyBorder(margem, margem + 6, margem + SOMBRA, margem + 6));
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int alt = getHeight() - SOMBRA;

            g2.setColor(new Color(110, 60, 170, 13));
            for (int i = 1; i <= SOMBRA; i++) {
                g2.fill(new RoundRectangle2D.Float(2, i, w - 4, alt, 24, 24));
            }

            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, alt, 24, 24));
            g2.setColor(new Color(236, 226, 248));
            g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, alt - 1, 24, 24));

            g2.dispose();
        }
    }

    // ------------------------------------------------------------------
    // Botões
    // ------------------------------------------------------------------
    private static JButton botaoBase(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(fonte(Font.BOLD, 13));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setFocusPainted(false);
        return botao;
    }

    // Rosa cheio (ação principal)
    public static JButton botaoPrimario(String texto) {
        JButton botao = botaoBase(texto);
        botao.setBackground(ROSA);
        botao.setForeground(Color.WHITE);
        botao.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; borderWidth: 0; focusWidth: 0; margin: 9,24,9,24; "
                        + "hoverBackground: #B02F96; pressedBackground: #9C2985;");
        return botao;
    }

    // Branco com contorno roxo (ação secundária)
    public static JButton botaoSecundario(String texto) {
        JButton botao = botaoBase(texto);
        botao.setBackground(Color.WHITE);
        botao.setForeground(ROXO_ESCURO);
        botao.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; borderWidth: 2; borderColor: #4C1D95; focusWidth: 0; margin: 7,22,7,22; "
                        + "hoverBackground: #F3E8FF; pressedBackground: #E9D5FF;");
        return botao;
    }

    // Contorno vermelho (excluir)
    public static JButton botaoPerigo(String texto) {
        JButton botao = botaoBase(texto);
        botao.setBackground(Color.WHITE);
        botao.setForeground(new Color(153, 27, 27));
        botao.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; borderWidth: 2; borderColor: #B91C1C; focusWidth: 0; margin: 6,18,6,18; "
                        + "hoverBackground: #FEE2E2; pressedBackground: #FECACA;");
        return botao;
    }

    // Filtro em forma de pílula (ativo = roxo escuro)
    public static JButton chip(String texto, boolean ativo) {
        JButton botao = botaoBase(texto);
        botao.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; borderWidth: 0; focusWidth: 0; margin: 8,20,8,20;");
        marcarChip(botao, ativo);
        return botao;
    }

    public static void marcarChip(JButton chip, boolean ativo) {
        if (ativo) {
            chip.setBackground(new Color(76, 29, 109));
            chip.setForeground(Color.WHITE);
        } else {
            chip.setBackground(Color.WHITE);
            chip.setForeground(ROXO_ESCURO);
        }
    }

    // ------------------------------------------------------------------
    // Campos e textos
    // ------------------------------------------------------------------
    public static JTextField campo(String placeholder) {
        JTextField campo = new JTextField();
        campo.setFont(fonte(Font.PLAIN, 13));
        campo.setPreferredSize(new Dimension(0, 38));
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        campo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #FFFFFF; borderColor: #DCCBF0; focusedBorderColor: #7C3AED; margin: 6,12,6,12;");
        return campo;
    }

    // Campo de várias linhas (já dentro de uma rolagem com borda lilás)
    public static JScrollPane areaTexto(JTextArea area) {
        area.setFont(fonte(Font.PLAIN, 13));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 12, 8, 12));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(new LineBorder(BORDA, 1));
        return scroll;
    }

    // Texto corrido só para leitura (sem fundo)
    public static JTextArea textoLeitura(String conteudo, int tamanho) {
        JTextArea area = new JTextArea(conteudo);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setBorder(null);
        area.setMargin(new Insets(0, 0, 0, 0));
        area.setFont(fonte(Font.PLAIN, tamanho));
        area.setForeground(TEXTO);
        return area;
    }

    public static JLabel rotulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(fonte(Font.BOLD, 13));
        label.setForeground(ROXO_ESCURO);
        return label;
    }

    public static JLabel tituloSecao(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(fonte(Font.BOLD, 18));
        label.setForeground(ROXO_ESCURO);
        return label;
    }

    public static JLabel textoSecundario(String texto, int tamanho) {
        JLabel label = new JLabel(texto);
        label.setFont(fonte(Font.PLAIN, tamanho));
        label.setForeground(TEXTO_SEC);
        return label;
    }

    public static JLabel vazio(String texto) {
        JLabel label = new JLabel(texto, SwingConstants.CENTER) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        label.setFont(fonte(Font.PLAIN, 14));
        label.setForeground(TEXTO_SEC);
        label.setBorder(new EmptyBorder(30, 0, 30, 0));
        return label;
    }

    // Círculo lilás com a inicial do nome (no lugar da foto)
    public static JComponent avatarInicial(String nome, int tamanho) {
        final String inicial = (nome != null && !nome.trim().isEmpty())
                ? nome.trim().substring(0, 1).toUpperCase() : "V";

        JComponent avatar = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(237, 226, 252));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(ROXO);
                g2.setFont(fonte(Font.BOLD, getWidth() / 2));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(inicial)) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(inicial, x, y);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(tamanho, tamanho));
        return avatar;
    }

    // Etiqueta arredondada (ex.: categoria, tipo do autor)
    public static JLabel pilula(String texto, Color fundo, Color cor) {
        return new Pilula(texto, fundo, cor);
    }

    private static class Pilula extends JLabel {
        private final Color fundo;

        Pilula(String texto, Color fundo, Color cor) {
            super(texto);
            this.fundo = fundo;
            setFont(fonte(Font.BOLD, 11));
            setForeground(cor);
            setOpaque(false);
            setBorder(new EmptyBorder(5, 12, 5, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fundo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}