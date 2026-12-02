package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import controller.RelatoController;
import model.Relato;
import model.StatusRelato;
import model.Usuario;
import view.Componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;

public class PainelEstatisticas extends JPanel {

    private final RelatoController relatoController = new RelatoController();

    private int totalRelatos = 0;
    private String localMaisFrequente = "Sem registros";
    private String tipoMaisFrequente = "Sem registros";
    private final Map<String, Integer> contagemPorLocal = new LinkedHashMap<>();
    private final Map<String, Integer> contagemPorTipo = new LinkedHashMap<>();

    public PainelEstatisticas(Usuario usuario) {
        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO_APP);

        carregarEstatisticas();
        montarPagina();
    }

    private void carregarEstatisticas() {
        contagemPorLocal.clear();
        contagemPorTipo.clear();
        totalRelatos = 0;

        try {
            List<Relato> relatos = relatoController.mostrarRelatos();
            if (relatos == null || relatos.isEmpty()) {
                return;
            }

            for (Relato r : relatos) {
                // Considera apenas relatos já APROVADOS nas estatísticas
                if (r.getStatus() != StatusRelato.APROVADO) {
                    continue;
                }

                totalRelatos++;

                String loc = (r.getLocal() != null && !r.getLocal().isBlank()) ? r.getLocal() : "Não informado";
                contagemPorLocal.put(loc, contagemPorLocal.getOrDefault(loc, 0) + 1);

                String tipo = formatarCategoria(r.getCategoria() != null ? r.getCategoria().name() : "OUTRO");
                contagemPorTipo.put(tipo, contagemPorTipo.getOrDefault(tipo, 0) + 1);
            }

            if (totalRelatos > 0) {
                localMaisFrequente = Collections.max(contagemPorLocal.entrySet(), Map.Entry.comparingByValue()).getKey();
                tipoMaisFrequente = Collections.max(contagemPorTipo.entrySet(), Map.Entry.comparingByValue()).getKey();
            }
        } catch (Exception e) {
            localMaisFrequente = "Erro ao carregar";
            tipoMaisFrequente = "Erro ao carregar";
        }
    }

    private void montarPagina() {
        Pilha pagina = new Pilha(0);
        pagina.adicionar(LogoRedeLilas.criarBannerHorizontal(
                "Estatísticas de Ocorrências",
                "Panorama de relatos ocorridos, locais com maior incidência e tipos de assédio.",
                Icones.grafico(24, Color.WHITE)
        ), 10);

        JPanel gridCards = new JPanel(new GridLayout(1, 3, 14, 0));
        gridCards.setOpaque(false);
        gridCards.setBorder(new EmptyBorder(0, Tema.MARGEM_SOMBRA, 0, Tema.MARGEM_SOMBRA));

        gridCards.add(criarCardIndicador("Relatos ocorridos", String.valueOf(totalRelatos), "Relatos aprovados na rede"));
        gridCards.add(criarCardIndicador("Onde mais acontece", localMaisFrequente, "Local com maior incidência"));
        gridCards.add(criarCardIndicador("Tipo mais recorrente", tipoMaisFrequente, "Categoria predominante"));
        pagina.adicionar(gridCards, 12);

        JPanel gridGraficos = new JPanel(new GridLayout(1, 2, 14, 0));
        gridGraficos.setOpaque(false);
        gridGraficos.setBorder(new EmptyBorder(0, Tema.MARGEM_SOMBRA, 0, Tema.MARGEM_SOMBRA));
        gridGraficos.setPreferredSize(new Dimension(0, 320));

        gridGraficos.add(criarCardLocais());
        gridGraficos.add(criarCardTiposAssedio());
        pagina.adicionar(gridGraficos, 0);

        PainelRolavel corpo = new PainelRolavel(new BorderLayout());
        corpo.setOpaque(false);
        corpo.setBorder(new EmptyBorder(22, 28, 16, 20));
        corpo.add(pagina, BorderLayout.NORTH);

        JScrollPane rolagem = new JScrollPane(corpo);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(28);

        add(rolagem, BorderLayout.CENTER);
    }

    private String formatarCategoria(String raw) {
        return switch (raw) {
            case "ASSEDIO_MORAL" -> "Assédio Moral";
            case "ASSEDIO_SEXUAL" -> "Assédio Sexual";
            case "DISCRIMINACAO" -> "Discriminação";
            case "OPRESSAO" -> "Opressão";
            default -> "Outros";
        };
    }

    private CartaoArredondado criarCardIndicador(String titulo, String destaque, String legenda) {
        CartaoArredondado card = new CartaoArredondado(Tema.BRANCO, null, 20, true);
        card.setPreenchimento(16, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel(titulo.toUpperCase());
        lblTitulo.setFont(Tema.fonte(Font.BOLD, 11));
        lblTitulo.setForeground(Tema.PRIMARIA);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblValor = new JLabel(destaque);
        lblValor.setFont(Tema.fonte(Font.BOLD, 19));
        lblValor.setForeground(Tema.PRIMARIA_ESCURA);
        lblValor.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblLeg = new JLabel(legenda);
        lblLeg.setFont(Tema.fonte(Font.PLAIN, 12));
        lblLeg.setForeground(Tema.TEXTO_SUAVE);
        lblLeg.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(6));
        card.add(lblValor);
        card.add(Box.createVerticalStrut(4));
        card.add(lblLeg);
        return card;
    }

    private CartaoArredondado criarCardLocais() {
        CartaoArredondado card = new CartaoArredondado(Tema.BRANCO, null, 22, true);
        card.setPreenchimento(20, 22);
        card.setLayout(new BorderLayout(0, 14));

        JLabel lbl = new JLabel("Onde mais acontecem assédios");
        lbl.setFont(Tema.fonte(Font.BOLD, 16));
        lbl.setForeground(Tema.PRIMARIA_ESCURA);
        card.add(lbl, BorderLayout.NORTH);

        JPanel listaBarras = new JPanel();
        listaBarras.setLayout(new BoxLayout(listaBarras, BoxLayout.Y_AXIS));
        listaBarras.setOpaque(false);

        if (contagemPorLocal.isEmpty()) {
            JLabel vazio = new JLabel("Nenhum relato aprovado registrado ainda.");
            vazio.setFont(Tema.fonte(Font.PLAIN, 13));
            vazio.setForeground(Tema.TEXTO_SUAVE);
            listaBarras.add(vazio);
        } else {
            int max = contagemPorLocal.values().stream().max(Integer::compareTo).orElse(1);
            for (Map.Entry<String, Integer> entry : contagemPorLocal.entrySet()) {
                JPanel item = new JPanel(new BorderLayout(0, 5));
                item.setOpaque(false);
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

                JPanel topoItem = new JPanel(new BorderLayout());
                topoItem.setOpaque(false);

                JLabel lblNome = new JLabel(entry.getKey());
                lblNome.setFont(Tema.fonte(Font.BOLD, 13));
                lblNome.setForeground(Tema.PRIMARIA_ESCURA);

                JLabel lblQtd = new JLabel(entry.getValue() + " relatos");
                lblQtd.setFont(Tema.fonte(Font.PLAIN, 12));
                lblQtd.setForeground(Tema.TEXTO_SUAVE);

                topoItem.add(lblNome, BorderLayout.WEST);
                topoItem.add(lblQtd, BorderLayout.EAST);

                JProgressBar barra = new JProgressBar(0, max);
                barra.setValue(entry.getValue());
                barra.setPreferredSize(new Dimension(0, 10));
                barra.setForeground(Tema.PRIMARIA);
                barra.setBackground(new Color(243, 232, 255));
                barra.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");

                item.add(topoItem, BorderLayout.NORTH);
                item.add(barra, BorderLayout.SOUTH);

                listaBarras.add(item);
                listaBarras.add(Box.createVerticalStrut(10));
            }
        }

        card.add(listaBarras, BorderLayout.CENTER);
        return card;
    }

    private CartaoArredondado criarCardTiposAssedio() {
        CartaoArredondado card = new CartaoArredondado(Tema.BRANCO, null, 22, true);
        card.setPreenchimento(20, 22);
        card.setLayout(new BorderLayout(0, 12));

        JLabel lbl = new JLabel("Tipos de assédios registrados");
        lbl.setFont(Tema.fonte(Font.BOLD, 16));
        lbl.setForeground(Tema.PRIMARIA_ESCURA);
        card.add(lbl, BorderLayout.NORTH);

        if (contagemPorTipo.isEmpty()) {
            JLabel vazio = new JLabel("Nenhum relato aprovado registrado ainda.");
            vazio.setFont(Tema.fonte(Font.PLAIN, 13));
            vazio.setForeground(Tema.TEXTO_SUAVE);
            card.add(vazio, BorderLayout.CENTER);
            return card;
        }

        JPanel conteudo = new JPanel(new GridLayout(1, 2, 12, 0));
        conteudo.setOpaque(false);

        Color[] paleta = {
                Tema.PRIMARIA,
                new Color(192, 132, 252),
                new Color(236, 72, 153),
                new Color(245, 158, 11),
                new Color(148, 163, 184)
        };

        int somaTotal = contagemPorTipo.values().stream().mapToInt(Integer::intValue).sum();

        JPanel rosca = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int d = Math.min(getWidth(), getHeight()) - 24;
                int x = (getWidth() - d) / 2;
                int y = (getHeight() - d) / 2;

                int inicio = 90;
                int idx = 0;
                for (int valor : contagemPorTipo.values()) {
                    int angulo = (int) Math.round((double) valor / Math.max(1, somaTotal) * 360.0);
                    g2.setColor(paleta[idx % paleta.length]);
                    g2.fillArc(x, y, d, d, inicio, -angulo);
                    inicio -= angulo;
                    idx++;
                }

                int furo = (int) (d * 0.56);
                g2.setColor(Tema.BRANCO);
                g2.fillOval(x + (d - furo) / 2, y + (d - furo) / 2, furo, furo);
                g2.dispose();
            }
        };
        rosca.setOpaque(false);

        JPanel legenda = new JPanel();
        legenda.setLayout(new BoxLayout(legenda, BoxLayout.Y_AXIS));
        legenda.setOpaque(false);
        legenda.setBorder(new EmptyBorder(18, 0, 0, 0));

        int idx = 0;
        for (Map.Entry<String, Integer> entry : contagemPorTipo.entrySet()) {
            int pct = (int) Math.round((double) entry.getValue() / Math.max(1, somaTotal) * 100.0);
            Color cor = paleta[idx % paleta.length];

            JPanel linhaLeg = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
            linhaLeg.setOpaque(false);
            linhaLeg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

            JPanel bolinha = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(cor);
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.dispose();
                }
            };
            bolinha.setPreferredSize(new Dimension(11, 11));
            bolinha.setOpaque(false);

            JLabel lblItem = new JLabel(entry.getKey() + " (" + pct + "%)");
            lblItem.setFont(Tema.fonte(Font.BOLD, 12));
            lblItem.setForeground(Tema.PRIMARIA_ESCURA);

            linhaLeg.add(bolinha);
            linhaLeg.add(lblItem);
            legenda.add(linhaLeg);
            legenda.add(Box.createVerticalStrut(4));
            idx++;
        }

        conteudo.add(rosca);
        conteudo.add(legenda);
        card.add(conteudo, BorderLayout.CENTER);
        return card;
    }
}