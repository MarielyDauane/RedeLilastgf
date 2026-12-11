package view.Adm;

import controller.AdministradorController;
import model.Administrador;
import model.ResumoAdministracao;
import util.Tarefa;
import view.Aluno.LoginView;
import view.Aluno.LogoRedeLilas;
import view.Aluno.PainelEstatisticas;
import view.Comunidade.PainelComunidades;
import view.Voluntario.PainelPerfisVoluntarios;
import view.Componentes.Botoes;
import view.Componentes.Tema;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.BiFunction;

/**
 * Janela principal da administração (RFA01–RFA06).
 * Menu lateral + cabeçalho da página + área de conteúdo.
 */
public class JanelaAdministrador extends JFrame {

    /** Toda página do painel sabe recarregar seus dados. */
    interface Pagina {
        void recarregar();
    }

    private final AdministradorController controller;

    private final JPanel conteudo = new JPanel(new BorderLayout());
    private final JLabel lblTitulo = ComponentesAdm.texto("", Font.BOLD, 22, Tema.TEXTO);
    private final JLabel lblSubtitulo = ComponentesAdm.texto("", Font.PLAIN, 13, Tema.TEXTO_SUAVE);

    private ItemMenu itemVisaoGeral;
    private ItemMenu itemModeracao;
    private ItemMenu itemUsuarias;
    private ItemMenu itemComunidades;
    private ItemMenu itemComunicados;
    private ItemMenu itemFeed;
    private ItemMenu itemRedeComunidades;
    private ItemMenu itemVoluntarios;
    private ItemMenu itemEstatisticas;
    private PainelComunidades painelRedeComunidades;
    private Pagina paginaAtual;

    public JanelaAdministrador(Administrador logada) {
        this(new AdministradorController(logada));
    }

    public JanelaAdministrador(AdministradorController controller) {
        this.controller = controller;

        setTitle("Rede Lilás · Administração");
        setSize(1320, 820);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(criarMenuLateral(), BorderLayout.WEST);
        raiz.add(criarAreaPrincipal(), BorderLayout.CENTER);
        setContentPane(raiz);

        abrirVisaoGeral();
    }

    // ------------------------------------------------------------------
    // Navegação (pública para as páginas chamarem umas às outras)
    // ------------------------------------------------------------------

    public void abrirVisaoGeral() {
        mostrar(new PainelVisaoGeral(controller, this), itemVisaoGeral,
                "Visão geral", "Resumo da moderação e dos cadastros da Rede Lilás");
    }

    public void abrirModeracao() {
        mostrar(new PainelModeracaoRelatos(controller, this), itemModeracao,
                "Moderação de relatos", "Analise os relatos enviados antes de publicá-los no feed");
    }

    public void abrirUsuarias() {
        mostrar(new PainelGestaoUsuarias(controller, this), itemUsuarias,
                "Gestão de usuárias", "Aprove pedidos de cadastro e gerencie as contas da rede");
    }

    public void abrirComunidades() {
        mostrar(new PainelModeracaoComunidades(controller, this), itemComunidades,
                "Comunidades", "Aprove ou reprove as solicitações de novas comunidades");
    }

    public void abrirComunicados() {
        mostrar(new PainelModeracaoComunicados(controller, this), itemComunicados,
                "Comunicados", "Aprove ou reprove os comunicados enviados por gestores e voluntárias");
    }

    public void abrirFeed() {
        mostrar(new PainelFeedAdmin(controller, this), itemFeed,
                "Feed publicado", "Relatos aprovados, como a comunidade vê");
    }

    /** Todas as comunidades (explorar, entrar, conversar), como as usuárias veem. */
    public void abrirRedeComunidades() {
        if (painelRedeComunidades == null) {
            painelRedeComunidades = new PainelComunidades(controller.getLogada());
        }
        mostrar(painelRedeComunidades, itemRedeComunidades,
                "Explorar comunidades", "Todas as comunidades da rede, com acesso às conversas");
        painelRedeComunidades.recarregar();
    }

    public void abrirVoluntarios() {
        mostrar(new PainelPerfisVoluntarios(), itemVoluntarios,
                "Voluntários", "Perfis das voluntárias da Rede Lilás");
    }

    public void abrirEstatisticas() {
        mostrar(new PainelEstatisticas(controller.getLogada()), itemEstatisticas,
                "Estatísticas", "Panorama dos relatos aprovados na rede");
    }

    /** Atualiza os números dos selos do menu (chamado após cada decisão). */
    public void atualizarContadores() {
        Tarefa.executar(controller::carregarResumo, this::aplicarContadores, e -> { });
    }

    private void aplicarContadores(ResumoAdministracao r) {
        itemModeracao.setContador(r.relatosAguardando());
        itemUsuarias.setContador(r.getCadastrosPendentes());
        itemComunidades.setContador(r.getComunidadesPendentes());
    }

    private void mostrar(JComponent pagina, ItemMenu item, String titulo, String subtitulo) {
        conteudo.removeAll();
        conteudo.add(pagina, BorderLayout.CENTER);
        conteudo.revalidate();
        conteudo.repaint();
        if (painelRedeComunidades != null && pagina != painelRedeComunidades) {
            painelRedeComunidades.pausar();
        }
        paginaAtual = (pagina instanceof Pagina p) ? p : null;
        lblTitulo.setText(titulo);
        lblSubtitulo.setText(subtitulo);
        for (ItemMenu i : new ItemMenu[]{itemVisaoGeral, itemModeracao, itemUsuarias, itemComunidades, itemComunicados, itemFeed,
                itemRedeComunidades, itemVoluntarios, itemEstatisticas}) {
            i.setSelecionado(i == item);
        }
        atualizarContadores();
    }

    // ------------------------------------------------------------------
    // Montagem
    // ------------------------------------------------------------------

    private JComponent criarMenuLateral() {
        JPanel menu = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Tema.MENU_TOPO, 0, getHeight(), Tema.MENU_BASE));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        menu.setPreferredSize(new Dimension(256, 0));
        menu.setBorder(new EmptyBorder(24, 16, 20, 16));

        // Marca
        JPanel marca = new JPanel(new BorderLayout(12, 0));
        marca.setOpaque(false);
        marca.setBorder(new EmptyBorder(0, 6, 26, 0));
        marca.add(new LogoRedeLilas(46), BorderLayout.WEST);
        JPanel nomes = new JPanel();
        nomes.setOpaque(false);
        nomes.setLayout(new BoxLayout(nomes, BoxLayout.Y_AXIS));
        nomes.add(Box.createVerticalStrut(4));
        nomes.add(ComponentesAdm.texto("Rede Lilás", Font.BOLD, 19, Color.WHITE));
        nomes.add(ComponentesAdm.texto("Administração", Font.PLAIN, 12, new Color(0xD9C6F2)));
        marca.add(nomes, BorderLayout.CENTER);

        // Itens
        JPanel itens = new JPanel();
        itens.setOpaque(false);
        itens.setLayout(new BoxLayout(itens, BoxLayout.Y_AXIS));
        itens.add(rotuloSecao("PAINEL"));
        itemVisaoGeral = new ItemMenu("Visão geral", IconesAdm::painel, this::abrirVisaoGeral);
        itens.add(itemVisaoGeral);
        itens.add(Box.createVerticalStrut(18));
        itens.add(rotuloSecao("MODERAÇÃO"));
        itemModeracao = new ItemMenu("Relatos", IconesAdm::escudo, this::abrirModeracao);
        itemUsuarias = new ItemMenu("Usuárias", IconesAdm::pessoas, this::abrirUsuarias);
        itemComunidades = new ItemMenu("Comunidades", IconesAdm::pessoas, this::abrirComunidades);
        itemComunicados = new ItemMenu("Comunicados", IconesAdm::feed, this::abrirComunicados);
        itemFeed = new ItemMenu("Feed publicado", IconesAdm::feed, this::abrirFeed);
        itens.add(itemModeracao);
        itens.add(Box.createVerticalStrut(4));
        itens.add(itemUsuarias);
        itens.add(Box.createVerticalStrut(4));
        itens.add(itemComunidades);
        itens.add(Box.createVerticalStrut(4));
        itens.add(itemComunicados);
        itens.add(Box.createVerticalStrut(4));
        itens.add(itemFeed);
        itens.add(Box.createVerticalStrut(18));
        itens.add(rotuloSecao("REDE"));
        itemRedeComunidades = new ItemMenu("Explorar comunidades", IconesAdm::pessoas, this::abrirRedeComunidades);
        itemVoluntarios = new ItemMenu("Voluntários", IconesAdm::pessoas, this::abrirVoluntarios);
        itemEstatisticas = new ItemMenu("Estatísticas", IconesAdm::painel, this::abrirEstatisticas);
        itens.add(itemRedeComunidades);
        itens.add(Box.createVerticalStrut(4));
        itens.add(itemVoluntarios);
        itens.add(Box.createVerticalStrut(4));
        itens.add(itemEstatisticas);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(marca, BorderLayout.NORTH);
        topo.add(itens, BorderLayout.CENTER);

        menu.add(topo, BorderLayout.NORTH);
        menu.add(criarCartaoConta(), BorderLayout.SOUTH);
        return menu;
    }

    private JComponent criarCartaoConta() {
        Administrador adm = controller.getLogada();

        JPanel cartao = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        cartao.setOpaque(false);
        cartao.setBorder(new EmptyBorder(12, 12, 12, 8));

        cartao.add(new ComponentesAdm.Avatar(adm.getNome(), 38), BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel nome = ComponentesAdm.texto(adm.getNome(), Font.BOLD, 13, Color.WHITE);
        JLabel email = ComponentesAdm.texto(adm.getEmail(), Font.PLAIN, 11, new Color(0xD9C6F2));
        nome.setToolTipText(adm.getNome());
        email.setToolTipText(adm.getEmail());
        textos.add(nome);
        textos.add(email);
        textos.setPreferredSize(new Dimension(130, 34));
        cartao.add(textos, BorderLayout.CENTER);

        JButton sair = new JButton(IconesAdm.sair(18, new Color(0xF2E8FF)));
        sair.setToolTipText("Sair da conta");
        sair.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sair.putClientProperty("FlatLaf.style",
                "arc: 12; borderWidth: 0; focusWidth: 0; background: #00000000; hoverBackground: #FFFFFF22; pressedBackground: #FFFFFF33");
        sair.setContentAreaFilled(false);
        sair.setPreferredSize(new Dimension(36, 36));
        sair.addActionListener(e -> sair());
        cartao.add(sair, BorderLayout.EAST);
        return cartao;
    }

    private JComponent criarAreaPrincipal() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(Tema.FUNDO_APP);

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(Tema.BRANCO);
        cabecalho.setBorder(new MatteBorder(0, 0, 1, 0, Tema.BORDA));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setBorder(new EmptyBorder(18, 28, 18, 0));
        textos.add(lblTitulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(lblSubtitulo);

        String hoje = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("pt-BR")));
        JLabel data = ComponentesAdm.texto(hoje.substring(0, 1).toUpperCase() + hoje.substring(1),
                Font.PLAIN, 13, Tema.TEXTO_SUAVE);

        JButton atualizar = Botoes.contorno("Atualizar", Tema.PRIMARIA, IconesAdm.atualizar(15, Tema.PRIMARIA));
        atualizar.setFont(Tema.fonte(Font.BOLD, 13));
        atualizar.addActionListener(e -> {
            if (paginaAtual != null) paginaAtual.recarregar();
            atualizarContadores();
        });

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        direita.setOpaque(false);
        direita.setBorder(new EmptyBorder(22, 0, 0, 28));
        direita.add(data);
        direita.add(atualizar);

        cabecalho.add(textos, BorderLayout.CENTER);
        cabecalho.add(direita, BorderLayout.EAST);

        conteudo.setOpaque(false);
        conteudo.setBorder(new EmptyBorder(24, 28, 24, 28));

        area.add(cabecalho, BorderLayout.NORTH);
        area.add(conteudo, BorderLayout.CENTER);
        return area;
    }

    private JLabel rotuloSecao(String texto) {
        JLabel l = ComponentesAdm.texto(texto, Font.BOLD, 11, new Color(0xB89BE0));
        l.setBorder(new EmptyBorder(0, 12, 8, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void sair() {
        int r = JOptionPane.showConfirmDialog(this, "Deseja sair da área administrativa?", "Sair",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            dispose();
            new LoginView().setVisible(true);
        }
    }

    // ------------------------------------------------------------------
    // Item do menu lateral
    // ------------------------------------------------------------------

    private static final class ItemMenu extends JComponent {
        private final String texto;
        private final BiFunction<Integer, Color, Icon> icone;
        private boolean selecionado;
        private boolean sobre;
        private int contador;

        ItemMenu(String texto, BiFunction<Integer, Color, Icon> icone, Runnable acao) {
            this.texto = texto;
            this.icone = icone;
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(224, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { acao.run(); }
                @Override public void mouseEntered(MouseEvent e) { sobre = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { sobre = false; repaint(); }
            });
        }

        void setSelecionado(boolean s) {
            selecionado = s;
            repaint();
        }

        void setContador(int c) {
            contador = c;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            if (selecionado) {
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, 14, 14);
            } else if (sobre) {
                g2.setColor(new Color(255, 255, 255, 26));
                g2.fillRoundRect(0, 0, w, h, 14, 14);
            }

            Color corTexto = selecionado ? Tema.PRIMARIA_ESCURA : new Color(0xEDE3FA);
            Icon i = icone.apply(19, selecionado ? Tema.PRIMARIA : new Color(0xD9C6F2));
            i.paintIcon(this, g2, 14, (h - 19) / 2);

            g2.setFont(Tema.fonte(selecionado ? Font.BOLD : Font.PLAIN, 14));
            g2.setColor(corTexto);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texto, 46, (h + fm.getAscent() - fm.getDescent()) / 2);

            if (contador > 0) {
                String s = contador > 99 ? "99+" : String.valueOf(contador);
                g2.setFont(Tema.fonte(Font.BOLD, 11));
                FontMetrics fb = g2.getFontMetrics();
                int bw = Math.max(22, fb.stringWidth(s) + 12);
                int bh = 20;
                int bx = w - bw - 12;
                int by = (h - bh) / 2;
                g2.setColor(Tema.ACENTO);
                g2.fillRoundRect(bx, by, bw, bh, bh, bh);
                g2.setColor(Color.WHITE);
                g2.drawString(s, bx + (bw - fb.stringWidth(s)) / 2, by + (bh + fb.getAscent() - fb.getDescent()) / 2);
            }
            g2.dispose();
        }
    }
}
