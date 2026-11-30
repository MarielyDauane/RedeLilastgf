package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import model.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PainelEstatisticas extends JPanel {

    private static final Color COR_FUNDO = new Color(248, 243, 252);
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);
    private static final Color COR_TEXTO_TITULO = new Color(59, 13, 96);
    private static final Color COR_TEXTO_SEC = new Color(115, 95, 135);

    public PainelEstatisticas(Usuario usuario) {
        setLayout(new BorderLayout(0, 18));
        setBackground(COR_FUNDO);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        // Cabeçalho
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel titulo = new JLabel("📊 Estatísticas da Rede Lilás");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(COR_TEXTO_TITULO);

        JComboBox<String> cbPeriodo = new JComboBox<>(new String[]{"Últimos 30 dias", "Últimos 6 meses", "Todo o período"});
        cbPeriodo.setPreferredSize(new Dimension(170, 36));
        cbPeriodo.putClientProperty(FlatClientProperties.STYLE, "arc: 14; background: #FFFFFF; borderColor: #E2D4F0;");

        header.add(titulo, BorderLayout.WEST);
        header.add(cbPeriodo, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Corpo: 4 Cards de Métricas + 2 Gráficos
        JPanel corpo = new JPanel(new BorderLayout(0, 18));
        corpo.setOpaque(false);

        JPanel gridCards = new JPanel(new GridLayout(1, 4, 16, 0));
        gridCards.setOpaque(false);
        gridCards.setPreferredSize(new Dimension(0, 110));

        gridCards.add(criarCardIndicador("💬", "1.240", "Total de relatos"));
        gridCards.add(criarCardIndicador("💭", "8.735", "Total de comentários"));
        gridCards.add(criarCardIndicador("👥", "12.420", "Usuárias cadastradas"));
        gridCards.add(criarCardIndicador("⏳", "45", "Aguardando aprovação"));

        JPanel gridGraficos = new JPanel(new GridLayout(1, 2, 18, 0));
        gridGraficos.setOpaque(false);

        gridGraficos.add(criarCardGraficoBarras());
        gridGraficos.add(criarCardGraficoRosca());

        corpo.add(gridCards, BorderLayout.NORTH);
        corpo.add(gridGraficos, BorderLayout.CENTER);

        add(corpo, BorderLayout.CENTER);
    }

    private JPanel criarCardIndicador(String icone, String numero, String legenda) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 20;");

        JLabel lblIcone = new JLabel(icone);
        lblIcone.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        lblIcone.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblNum = new JLabel(numero);
        lblNum.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblNum.setForeground(COR_TEXTO_TITULO);
        lblNum.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblLeg = new JLabel(legenda);
        lblLeg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblLeg.setForeground(COR_TEXTO_SEC);
        lblLeg.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(lblIcone);
        card.add(Box.createVerticalStrut(4));
        card.add(lblNum);
        card.add(Box.createVerticalStrut(2));
        card.add(lblLeg);
        return card;
    }

    private JPanel criarCardGraficoBarras() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(20, 22, 20, 22));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 22;");

        JLabel lbl = new JLabel("Relatos publicados por mês");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(COR_TEXTO_TITULO);
        card.add(lbl, BorderLayout.NORTH);

        JPanel grafico = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                String[] meses = {"Jul", "Ago", "Set", "Out", "Nov"};
                int[] valores = {180, 240, 210, 290, 320};
                int max = 350;

                int w = getWidth();
                int h = getHeight() - 35;
                int larguraBarra = 42;
                int espaco = (w - (meses.length * larguraBarra)) / (meses.length + 1);

                for (int i = 0; i < meses.length; i++) {
                    int alturaBarra = (int) ((double) valores[i] / max * (h - 20));
                    int x = espaco + i * (larguraBarra + espaco);
                    int y = h - alturaBarra;

                    g2.setColor(i == meses.length - 1 ? COR_PRIMARIA : new Color(192, 132, 252));
                    g2.fillRoundRect(x, y, larguraBarra, alturaBarra, 14, 14);

                    g2.setColor(COR_TEXTO_SEC);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    g2.drawString(meses[i], x + 10, h + 20);
                }
                g2.dispose();
            }
        };
        grafico.setOpaque(false);
        card.add(grafico, BorderLayout.CENTER);
        return card;
    }

    private JPanel criarCardGraficoRosca() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(20, 22, 20, 22));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 22;");

        JLabel lbl = new JLabel("Categorias mais utilizadas");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(COR_TEXTO_TITULO);
        card.add(lbl, BorderLayout.NORTH);

        JPanel conteudo = new JPanel(new GridLayout(1, 2, 10, 0));
        conteudo.setOpaque(false);

        JPanel rosca = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int d = Math.min(getWidth(), getHeight()) - 24;
                int x = (getWidth() - d) / 2;
                int y = (getHeight() - d) / 2;

                Color[] cores = {
                        new Color(124, 58, 237),
                        new Color(192, 132, 252),
                        new Color(244, 114, 182),
                        new Color(251, 191, 36)
                };
                int[] angulos = {126, 108, 72, 54}; // 35%, 30%, 20%, 15%
                int inicio = 90;

                for (int i = 0; i < angulos.length; i++) {
                    g2.setColor(cores[i]);
                    g2.fillArc(x, y, d, d, inicio, -angulos[i]);
                    inicio -= angulos[i];
                }

                // Furo central branco (efeito rosca)
                int furo = (int) (d * 0.55);
                g2.setColor(Color.WHITE);
                g2.fillOval(x + (d - furo) / 2, y + (d - furo) / 2, furo, furo);
                g2.dispose();
            }
        };
        rosca.setOpaque(false);

        JPanel legenda = new JPanel();
        legenda.setLayout(new BoxLayout(legenda, BoxLayout.Y_AXIS));
        legenda.setOpaque(false);
        legenda.setBorder(new EmptyBorder(35, 0, 0, 0));

        legenda.add(criarItemLegenda(new Color(124, 58, 237), "Assédio Moral — 35%"));
        legenda.add(Box.createVerticalStrut(10));
        legenda.add(criarItemLegenda(new Color(192, 132, 252), "Opressão — 30%"));
        legenda.add(Box.createVerticalStrut(10));
        legenda.add(criarItemLegenda(new Color(244, 114, 182), "Discriminação — 20%"));
        legenda.add(Box.createVerticalStrut(10));
        legenda.add(criarItemLegenda(new Color(251, 191, 36), "Outros — 15%"));

        conteudo.add(rosca);
        conteudo.add(legenda);
        card.add(conteudo, BorderLayout.CENTER);
        return card;
    }

    private JLabel criarItemLegenda(Color cor, String texto) {
        JLabel lbl = new JLabel("●  " + texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(cor.darker());
        return lbl;
    }
}