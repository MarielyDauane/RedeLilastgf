package view.Adm;

import controller.AdministradorController;
import model.RelatoModeracao;
import model.ResumoAdministracao;
import model.StatusCadastro;
import model.StatusRelato;
import model.UsuarioGestao;
import util.Mensagens;
import util.Tarefa;
import view.Componentes.CartaoArredondado;
import view.Componentes.Tema;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Locale;

/** Página inicial: indicadores, fila de moderação, cadastros e gráfico por categoria. */
class PainelVisaoGeral extends JPanel implements JanelaAdministrador.Pagina {

    private record Dados(ResumoAdministracao resumo, List<RelatoModeracao> fila, List<UsuarioGestao> pendentes) { }

    private final AdministradorController controller;
    private final JanelaAdministrador janela;

    PainelVisaoGeral(AdministradorController controller, JanelaAdministrador janela) {
        super(new BorderLayout());
        this.controller = controller;
        this.janela = janela;
        setOpaque(false);
        add(ComponentesAdm.texto("Carregando…", Font.PLAIN, 14, Tema.TEXTO_SUAVE), BorderLayout.NORTH);
        recarregar();
    }

    @Override
    public void recarregar() {
        Tarefa.executar(() -> new Dados(
                        controller.carregarResumo(),
                        controller.listarFilaModeracao(),
                        controller.listarUsuarios().stream()
                                .filter(u -> u.getStatus() == StatusCadastro.PENDENTE)
                                .toList()),
                this::montar,
                e -> Mensagens.erro(this, e));
    }

    private void montar(Dados d) {
        removeAll();
        ResumoAdministracao r = d.resumo();

        JPanel indicadores = new JPanel(new GridLayout(1, 4, 18, 0));
        indicadores.setOpaque(false);
        indicadores.add(ComponentesAdm.indicador(IconesAdm.escudo(20, ComponentesAdm.AMBAR), ComponentesAdm.AMBAR,
                String.valueOf(r.relatosAguardando()), "Relatos aguardando",
                r.relatos(StatusRelato.EM_ANALISE) + " em análise", janela::abrirModeracao));
        indicadores.add(ComponentesAdm.indicador(IconesAdm.pessoas(20, Tema.ACENTO), Tema.ACENTO,
                String.valueOf(r.getCadastrosPendentes()), "Cadastros pendentes",
                r.getCadastrosAtrasados() > 0 ? r.getCadastrosAtrasados() + " há mais de 24h" : "Todos dentro do prazo de 24h",
                janela::abrirUsuarias));
        indicadores.add(ComponentesAdm.indicador(IconesAdm.check(20, ComponentesAdm.VERDE), ComponentesAdm.VERDE,
                String.valueOf(r.relatos(StatusRelato.APROVADO)), "Relatos publicados",
                r.relatos(StatusRelato.REJEITADO) + " rejeitados", janela::abrirFeed));
        String media = r.getHorasMediaModeracao() == null ? "–"
                : String.format(Locale.forLanguageTag("pt-BR"), "%.1f h", r.getHorasMediaModeracao());
        indicadores.add(ComponentesAdm.indicador(IconesAdm.relogio(20, ComponentesAdm.AZUL), ComponentesAdm.AZUL,
                media, "Tempo médio de moderação", r.getUsuariasAtivas() + " usuárias ativas na rede", null));

        JPanel corpo = new JPanel(new GridBagLayout());
        corpo.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;

        g.gridx = 0; g.gridy = 0; g.gridheight = 2; g.weightx = 0.58; g.weighty = 1;
        g.insets = new Insets(0, 0, 0, 18);
        corpo.add(cartaoFila(d.fila()), g);

        g.gridx = 1; g.gridy = 0; g.gridheight = 1; g.weightx = 0.42; g.weighty = 0;
        g.insets = new Insets(0, 0, 18, 0);
        corpo.add(cartaoCategorias(r), g);

        g.gridy = 1; g.weighty = 1;
        g.insets = new Insets(0, 0, 0, 0);
        corpo.add(cartaoCadastros(d.pendentes()), g);

        JPanel tudo = new JPanel(new BorderLayout(0, 20));
        tudo.setOpaque(false);
        tudo.add(indicadores, BorderLayout.NORTH);
        tudo.add(corpo, BorderLayout.CENTER);

        add(tudo, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    // ------------------------------------------------------------------

    private JComponent cartaoFila(List<RelatoModeracao> fila) {
        CartaoArredondado c = cartaoComTitulo("Fila de moderação",
                fila.isEmpty() ? "Nenhum relato aguardando" : fila.size() + " relato(s) aguardando decisão",
                "Abrir moderação", janela::abrirModeracao);

        if (fila.isEmpty()) {
            c.add(ComponentesAdm.estadoVazio(IconesAdm.check(34, ComponentesAdm.VERDE),
                    "Tudo em dia!", "Não há relatos aguardando moderação."), BorderLayout.CENTER);
            return c;
        }

        JPanel lista = new JPanel();
        lista.setOpaque(false);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        int n = Math.min(6, fila.size());
        for (int i = 0; i < n; i++) {
            if (i > 0) lista.add(ComponentesAdm.separador());
            lista.add(linhaRelato(fila.get(i)));
        }
        lista.add(Box.createVerticalGlue());
        c.add(lista, BorderLayout.CENTER);
        return c;
    }

    private JComponent linhaRelato(RelatoModeracao rel) {
        JPanel linha = new JPanel(new BorderLayout(14, 0));
        linha.setOpaque(false);
        linha.setBorder(new EmptyBorder(12, 0, 12, 0));
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        Color cor = ComponentesAdm.cor(rel.getCategoria());
        JComponent marcador = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cor);
                g2.fillRoundRect(0, 2, 4, getHeight() - 4, 4, 4);
                g2.dispose();
            }
        };
        marcador.setPreferredSize(new Dimension(4, 40));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(ComponentesAdm.texto(rel.getTitulo(), Font.BOLD, 14, Tema.TEXTO));
        textos.add(Box.createVerticalStrut(3));
        String meta = ComponentesAdm.rotulo(rel.getCategoria()) + "  ·  " + rel.getLocal()
                + "  ·  " + ComponentesAdm.tempoRelativo(rel.getDataEnvio());
        textos.add(ComponentesAdm.texto(meta, Font.PLAIN, 12, Tema.TEXTO_SUAVE));

        JLabel acao = ComponentesAdm.texto("Revisar →", Font.BOLD, 13, Tema.PRIMARIA);
        acao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        acao.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { janela.abrirModeracao(); }
        });

        linha.add(marcador, BorderLayout.WEST);
        linha.add(textos, BorderLayout.CENTER);
        linha.add(acao, BorderLayout.EAST);
        return linha;
    }

    private JComponent cartaoCategorias(ResumoAdministracao r) {
        CartaoArredondado c = cartaoComTitulo("Relatos publicados por categoria",
                "Base para as estatísticas da rede", null, null);
        JPanel margem = new JPanel(new BorderLayout());
        margem.setOpaque(false);
        margem.setBorder(new EmptyBorder(8, 0, 0, 0));
        margem.add(new ComponentesAdm.GraficoCategorias(r.getAprovadosPorCategoria()), BorderLayout.CENTER);
        c.add(margem, BorderLayout.CENTER);
        return c;
    }

    private JComponent cartaoCadastros(List<UsuarioGestao> pendentes) {
        CartaoArredondado c = cartaoComTitulo("Pedidos de cadastro",
                pendentes.isEmpty() ? "Nenhum pedido aguardando" : pendentes.size() + " aguardando análise",
                "Ver todos", janela::abrirUsuarias);

        if (pendentes.isEmpty()) {
            c.add(ComponentesAdm.estadoVazio(IconesAdm.pessoas(30, Tema.TEXTO_DESABILITADO),
                    "Sem pedidos pendentes", "Novos cadastros aparecem aqui."), BorderLayout.CENTER);
            return c;
        }

        JPanel lista = new JPanel();
        lista.setOpaque(false);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        int n = Math.min(2, pendentes.size());
        for (int i = 0; i < n; i++) {
            UsuarioGestao u = pendentes.get(i);
            JPanel linha = new JPanel(new BorderLayout(12, 0));
            linha.setOpaque(false);
            linha.setBorder(new EmptyBorder(9, 0, 9, 0));
            linha.setAlignmentX(Component.LEFT_ALIGNMENT);
            linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            linha.add(new ComponentesAdm.Avatar(u.getNome(), 34), BorderLayout.WEST);
            JPanel t = new JPanel();
            t.setOpaque(false);
            t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
            t.add(ComponentesAdm.texto(u.getNome(), Font.BOLD, 13, Tema.TEXTO));
            t.add(ComponentesAdm.texto(u.getEmail(), Font.PLAIN, 12, Tema.TEXTO_SUAVE));
            linha.add(t, BorderLayout.CENTER);
            linha.add(ComponentesAdm.texto(ComponentesAdm.tempoRelativo(u.getDataCadastro()),
                    Font.PLAIN, 12, Tema.TEXTO_SUAVE), BorderLayout.EAST);
            lista.add(linha);
        }
        c.add(lista, BorderLayout.CENTER);
        return c;
    }

    private CartaoArredondado cartaoComTitulo(String titulo, String subtitulo, String link, Runnable acao) {
        CartaoArredondado c = ComponentesAdm.cartao();
        c.setPreenchimento(18, 22);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.setBorder(new EmptyBorder(0, 0, 8, 0));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(ComponentesAdm.texto(titulo, Font.BOLD, 16, Tema.TEXTO));
        textos.add(Box.createVerticalStrut(2));
        textos.add(ComponentesAdm.texto(subtitulo, Font.PLAIN, 12, Tema.TEXTO_SUAVE));
        topo.add(textos, BorderLayout.CENTER);

        if (link != null) {
            JLabel l = ComponentesAdm.texto(link + " →", Font.BOLD, 13, Tema.PRIMARIA);
            l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            l.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { acao.run(); }
            });
            topo.add(l, BorderLayout.EAST);
        }
        c.add(topo, BorderLayout.NORTH);
        return c;
    }
}
