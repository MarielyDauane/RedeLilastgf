package view.Adm;

import com.formdev.flatlaf.FlatClientProperties;
import model.CategoriaRelato;
import model.StatusCadastro;
import model.StatusRelato;
import view.Componentes.CartaoArredondado;
import view.Componentes.Tema;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/** Peças visuais reaproveitadas pelas telas da administração. */
final class ComponentesAdm {

    static final Color VERDE = new Color(0x2F8A64);
    static final Color VERMELHO = new Color(0xC2414F);
    static final Color AMBAR = new Color(0xC98410);
    static final Color AZUL = new Color(0x4F6FE8);
    static final Color LINHA = new Color(0xEEE7F7);

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
    private static final DateTimeFormatter DATA_CURTA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ComponentesAdm() { }

    // ------------------------------------------------------------------
    // Textos e formatos
    // ------------------------------------------------------------------

    static JLabel texto(String s, int estilo, float tamanho, Color cor) {
        JLabel l = new JLabel(s);
        l.setFont(Tema.fonte(estilo, tamanho));
        l.setForeground(cor);
        return l;
    }

    static String dataHora(LocalDateTime d) {
        return d == null ? "-" : d.format(DATA_HORA);
    }

    static String dataCurta(LocalDateTime d) {
        return d == null ? "-" : d.format(DATA_CURTA);
    }

    /** "agora", "há 5 min", "há 3 h", "há 2 dias", ou a data. */
    static String tempoRelativo(LocalDateTime d) {
        if (d == null) return "-";
        Duration dur = Duration.between(d, LocalDateTime.now());
        long min = dur.toMinutes();
        if (min < 1) return "agora";
        if (min < 60) return "há " + min + " min";
        long h = dur.toHours();
        if (h < 24) return "há " + h + " h";
        long dias = dur.toDays();
        if (dias < 7) return "há " + dias + (dias == 1 ? " dia" : " dias");
        return dataCurta(d);
    }

    static String rotulo(CategoriaRelato c) {
        return switch (c) {
            case ASSEDIO_MORAL -> "Assédio moral";
            case ASSEDIO_SEXUAL -> "Assédio sexual";
            case DISCRIMINACAO -> "Discriminação";
            case OPRESSAO -> "Opressão";
            case OUTRO -> "Outro";
        };
    }

    static Color cor(CategoriaRelato c) {
        return switch (c) {
            case ASSEDIO_MORAL -> Tema.PRIMARIA;
            case ASSEDIO_SEXUAL -> Tema.ACENTO;
            case DISCRIMINACAO -> AZUL;
            case OPRESSAO -> new Color(0xEE8A3C);
            case OUTRO -> new Color(0x8A8197);
        };
    }

    static Color cor(StatusRelato s) {
        return switch (s) {
            case PENDENTE, EM_ANALISE -> AMBAR;
            case APROVADO -> VERDE;
            case REJEITADO -> VERMELHO;
        };
    }

    static Color cor(StatusCadastro s) {
        return switch (s) {
            case PENDENTE -> AMBAR;
            case APROVADO -> VERDE;
            case REJEITADO -> VERMELHO;
        };
    }

    static String iniciais(String nome) {
        if (nome == null || nome.isBlank()) return "?";
        String[] partes = nome.trim().split("\\s+");
        String a = partes[0].substring(0, 1);
        String b = partes.length > 1 ? partes[partes.length - 1].substring(0, 1) : "";
        return (a + b).toUpperCase();
    }

    // ------------------------------------------------------------------
    // Campos e tabelas
    // ------------------------------------------------------------------

    static JTextField campoBusca(String placeholder) {
        JTextField campo = new JTextField();
        campo.setFont(Tema.fonte(Font.PLAIN, 13));
        campo.setPreferredSize(new Dimension(280, 38));
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        campo.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        campo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FFFFFF; borderColor: #E3D8F2; focusedBorderColor: #7C3FC8; margin: 0,6,0,6");
        return campo;
    }

    static JTable tabela(javax.swing.table.TableModel modelo) {
        JTable t = new JTable(modelo);
        t.setRowHeight(52);
        t.setShowGrid(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(LINHA);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(Tema.LILAS_CLARO);
        t.setSelectionForeground(Tema.TEXTO);
        t.setFont(Tema.fonte(Font.PLAIN, 13));
        t.setForeground(Tema.TEXTO);
        t.setBackground(Tema.BRANCO);
        t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        t.setAutoCreateRowSorter(false);
        t.getTableHeader().setReorderingAllowed(false);

        JTableHeader h = t.getTableHeader();
        h.setPreferredSize(new Dimension(0, 40));
        DefaultTableCellRenderer rh = new DefaultTableCellRenderer();
        rh.setFont(Tema.fonte(Font.BOLD, 12));
        h.setDefaultRenderer((table, value, sel, foco, row, col) -> {
            JLabel l = new JLabel(value == null ? "" : value.toString().toUpperCase());
            l.setFont(Tema.fonte(Font.BOLD, 11));
            l.setForeground(Tema.TEXTO_SUAVE);
            l.setOpaque(true);
            l.setBackground(Tema.FUNDO_SUAVE);
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                    new EmptyBorder(0, 16, 0, 8)));
            return l;
        });

        DefaultTableCellRenderer padrao = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean foco, int row, int col) {
                super.getTableCellRendererComponent(table, value, sel, false, row, col);
                setBorder(new EmptyBorder(0, 16, 0, 8));
                setForeground(col == 0 ? Tema.TEXTO : Tema.TEXTO_SUAVE);
                setFont(Tema.fonte(col == 0 ? Font.BOLD : Font.PLAIN, 13));
                return this;
            }
        };
        t.setDefaultRenderer(Object.class, padrao);
        return t;
    }

    static JScrollPane rolagem(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Tema.BRANCO);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Renderizador de célula que desenha uma "pílula" colorida (status). */
    static DefaultTableCellRenderer renderizadorPilula(java.util.function.Function<Object, Color> corDe,
                                                       java.util.function.Function<Object, String> textoDe) {
        return new DefaultTableCellRenderer() {
            private Color cor = Tema.TEXTO_SUAVE;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean foco, int row, int col) {
                super.getTableCellRendererComponent(table, "", sel, false, row, col);
                cor = value == null ? Tema.TEXTO_SUAVE : corDe.apply(value);
                setText(value == null ? "" : textoDe.apply(value));
                setFont(Tema.fonte(Font.BOLD, 12));
                setForeground(cor);
                setBorder(new EmptyBorder(0, 16, 0, 8));
                return this;
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                FontMetrics fm = g2.getFontMetrics(getFont());
                int w = fm.stringWidth(getText()) + 22;
                int h = 24;
                int x = 12;
                int y = (getHeight() - h) / 2;
                g2.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 30));
                g2.fillRoundRect(x, y, w, h, h, h);
                g2.setColor(cor);
                g2.fillOval(x + 8, y + h / 2 - 3, 6, 6);
                g2.setFont(getFont());
                g2.drawString(getText(), x + 18, y + (h + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
    }

    // ------------------------------------------------------------------
    // Blocos
    // ------------------------------------------------------------------

    static CartaoArredondado cartao() {
        CartaoArredondado c = new CartaoArredondado(Tema.BRANCO, Tema.BORDA, 18);
        c.setLayout(new BorderLayout());
        return c;
    }

    static JComponent estadoVazio(Icon icone, String titulo, String detalhe) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(48, 24, 48, 24));
        JLabel i = new JLabel(icone);
        JLabel t = texto(titulo, Font.BOLD, 15, Tema.TEXTO);
        JLabel d = texto(detalhe, Font.PLAIN, 13, Tema.TEXTO_SUAVE);
        for (JComponent c : new JComponent[]{i, t, d}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        p.add(Box.createVerticalGlue());
        p.add(i);
        p.add(Box.createVerticalStrut(12));
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(d);
        p.add(Box.createVerticalGlue());
        return p;
    }

    /** Linha "Rótulo ........ valor" usada nos painéis de detalhe. */
    static JPanel linhaDetalhe(String rotulo, String valor) {
        return linhaDetalhe(rotulo, valor, 118);
    }

    static JPanel linhaDetalhe(String rotulo, String valor, int larguraRotulo) {
        JPanel linha = new JPanel(new BorderLayout(12, 0));
        linha.setOpaque(false);
        linha.setBorder(new EmptyBorder(7, 0, 7, 0));
        JLabel r = texto(rotulo, Font.PLAIN, 13, Tema.TEXTO_SUAVE);
        r.setPreferredSize(new Dimension(larguraRotulo, 20));
        JLabel v = texto(valor, Font.BOLD, 13, Tema.TEXTO);
        v.setToolTipText(valor);
        linha.add(r, BorderLayout.WEST);
        linha.add(v, BorderLayout.CENTER);
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        return linha;
    }

    static JPanel separador() {
        JPanel s = new JPanel();
        s.setBackground(LINHA);
        s.setPreferredSize(new Dimension(1, 1));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        return s;
    }

    static JPanel linhaBotoes(JComponent... botoes) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        p.setOpaque(false);
        for (JComponent b : botoes) p.add(b);
        return p;
    }

    // ------------------------------------------------------------------
    // Componentes desenhados
    // ------------------------------------------------------------------

    /** Avatar circular com as iniciais do nome. */
    static final class Avatar extends JComponent {
        private final int tamanho;
        private String nome;

        Avatar(String nome, int tamanho) {
            this.nome = nome;
            this.tamanho = tamanho;
            Dimension d = new Dimension(tamanho, tamanho);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        void setNome(String nome) {
            this.nome = nome;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color[] par = Tema.parMedalha(nome);
            g2.setPaint(new GradientPaint(0, 0, par[0], tamanho, tamanho, par[1]));
            g2.fillOval(0, 0, tamanho, tamanho);
            g2.setColor(Color.WHITE);
            g2.setFont(Tema.fonte(Font.BOLD, tamanho * 0.38f));
            FontMetrics fm = g2.getFontMetrics();
            String s = iniciais(nome);
            g2.drawString(s, (tamanho - fm.stringWidth(s)) / 2, (tamanho + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    /** Ícone dentro de um círculo suave da mesma cor. */
    static final class IconeCircular extends JComponent {
        private final Icon icone;
        private final Color cor;
        private final int tamanho;

        IconeCircular(Icon icone, Color cor, int tamanho) {
            this.icone = icone;
            this.cor = cor;
            this.tamanho = tamanho;
            Dimension d = new Dimension(tamanho, tamanho);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 28));
            g2.fillRoundRect(0, 0, tamanho, tamanho, 14, 14);
            icone.paintIcon(this, g2, (tamanho - icone.getIconWidth()) / 2, (tamanho - icone.getIconHeight()) / 2);
            g2.dispose();
        }
    }

    /** Cartão de indicador do painel inicial. */
    static JComponent indicador(Icon icone, Color cor, String valor, String rotulo, String detalhe, Runnable aoClicar) {
        CartaoArredondado c = new CartaoArredondado(Tema.BRANCO, Tema.BORDA, 18);
        c.setPreenchimento(18, 20);
        c.setLayout(new BorderLayout(0, 14));

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(new IconeCircular(icone, cor, 40), BorderLayout.WEST);
        if (aoClicar != null) {
            JLabel ver = texto("Ver →", Font.BOLD, 12, Tema.PRIMARIA);
            topo.add(ver, BorderLayout.EAST);
        }

        JPanel corpo = new JPanel();
        corpo.setOpaque(false);
        corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
        JLabel v = texto(valor, Font.BOLD, 30, Tema.TEXTO);
        JLabel r = texto(rotulo, Font.BOLD, 13, Tema.TEXTO);
        JLabel d = texto(detalhe, Font.PLAIN, 12, Tema.TEXTO_SUAVE);
        corpo.add(v);
        corpo.add(Box.createVerticalStrut(2));
        corpo.add(r);
        corpo.add(Box.createVerticalStrut(2));
        corpo.add(d);

        c.add(topo, BorderLayout.NORTH);
        c.add(corpo, BorderLayout.CENTER);

        if (aoClicar != null) {
            c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            c.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { aoClicar.run(); }
            });
        }
        return c;
    }

    /** Barras horizontais: relatos aprovados por categoria. */
    static final class GraficoCategorias extends JComponent {
        private final Map<CategoriaRelato, Integer> dados;

        GraficoCategorias(Map<CategoriaRelato, Integer> dados) {
            this.dados = dados;
            Dimension d = new Dimension(300, CategoriaRelato.values().length * 40);
            setPreferredSize(d);
            setMinimumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int max = 1;
            for (int v : dados.values()) max = Math.max(max, v);

            int rotuloW = 120;
            int numW = 34;
            int barraW = Math.max(40, getWidth() - rotuloW - numW - 8);
            int y = 6;
            Font fRot = Tema.fonte(Font.PLAIN, 13);
            Font fNum = Tema.fonte(Font.BOLD, 13);
            for (CategoriaRelato c : CategoriaRelato.values()) {
                int v = dados.getOrDefault(c, 0);
                g2.setFont(fRot);
                g2.setColor(Tema.TEXTO);
                g2.drawString(rotulo(c), 0, y + 17);
                g2.setColor(Tema.FUNDO_SUAVE);
                g2.fillRoundRect(rotuloW, y + 6, barraW, 14, 14, 14);
                int w = v == 0 ? 0 : Math.max(14, Math.round(barraW * (v / (float) max)));
                g2.setColor(cor(c));
                if (w > 0) g2.fillRoundRect(rotuloW, y + 6, w, 14, 14, 14);
                g2.setFont(fNum);
                g2.setColor(Tema.TEXTO);
                String s = String.valueOf(v);
                g2.drawString(s, getWidth() - g2.getFontMetrics().stringWidth(s), y + 17);
                y += 40;
            }
            g2.dispose();
        }
    }

    /** Pílula de status fora de tabela (ex.: painel de detalhe). */
    static JLabel pilula(String texto, Color cor) {
        JLabel l = new JLabel(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.setColor(cor);
                g2.fillOval(10, getHeight() / 2 - 3, 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(Tema.fonte(Font.BOLD, 12));
        l.setForeground(cor);
        l.setBorder(new EmptyBorder(4, 22, 4, 12));
        l.setHorizontalAlignment(SwingConstants.LEFT);
        return l;
    }
}
