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
import view.Componentes.Tema;
import view.Voluntario.EstiloLilas;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Janela principal da administração (RFA01–RFA06).
 * Menu lateral + cabeçalho da página + área de conteúdo.
 */
public class JanelaAdministrador extends JFrame {

    /** Toda página do painel sabe recarregar seus dados. */
    interface Pagina {
        void recarregar();
    }

    // Mesmo padrão de cores e medidas das janelas do gestor e da voluntária.
    private static final Color COR_SIDEBAR = new Color(91, 44, 111);
    private static final Color COR_MENU = new Color(108, 54, 130);
    private static final Color COR_MENU_SOBRE = new Color(122, 66, 146);
    private static final Color COR_ATIVO = Tema.PRIMARIA;
    private static final Color COR_TEXTO_MENU = new Color(240, 230, 250);
    private static final Color COR_SAIR = new Color(120, 46, 98);
    private static final Color COR_SAIR_SOBRE = new Color(136, 58, 112);
    private static final Color FUNDO = new Color(242, 234, 251);
    private static final int LARGURA_MENU = 255;

    private final AdministradorController controller;

    private final JPanel conteudo = new JPanel(new BorderLayout());

    private ItemMenu itemVisaoGeral;
    private ItemMenu itemModeracao;
    private ItemMenu itemUsuarias;
    private ItemMenu itemComunidades;
    private ItemMenu itemComunicados;
    private ItemMenu itemFeed;
    private ItemMenu itemRedeComunidades;
    private ItemMenu itemVoluntarios;
    private ItemMenu itemEstatisticas;
    private ItemMenu itemPerfil;
    private PainelComunidades painelRedeComunidades;
    private JComponent paginaAtual;

    public JanelaAdministrador(Administrador logada) {
        this(new AdministradorController(logada));
    }

    public JanelaAdministrador(AdministradorController controller) {
        this.controller = controller;

        setTitle("Rede Lilás · Administração");
        setSize(1160, 810);
        setMinimumSize(new Dimension(1100, 640));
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
                "Visão geral", "Resumo da moderação e dos cadastros da Rede Lilás", EstiloLilas.ICONE_PESSOA);
    }

    public void abrirModeracao() {
        mostrar(new PainelModeracaoRelatos(controller, this), itemModeracao,
                "Moderação de relatos", "Analise os relatos enviados antes de publicá-los no feed", EstiloLilas.ICONE_BALAO);
    }

    public void abrirUsuarias() {
        mostrar(new PainelGestaoUsuarias(controller, this), itemUsuarias,
                "Gestão de usuárias", "Aprove pedidos de cadastro e gerencie as contas da rede", EstiloLilas.ICONE_GRUPO);
    }

    public void abrirComunidades() {
        mostrar(new PainelModeracaoComunidades(controller, this), itemComunidades,
                "Comunidades", "Aprove ou reprove as solicitações de novas comunidades", EstiloLilas.ICONE_GRUPO);
    }

    public void abrirComunicados() {
        mostrar(new PainelModeracaoComunicados(controller, this), itemComunicados,
                "Comunicados", "Aprove ou reprove os comunicados enviados por gestores e voluntárias", EstiloLilas.ICONE_BALAO);
    }

    public void abrirFeed() {
        mostrar(new PainelFeedAdmin(controller, this), itemFeed,
                "Feed publicado", "Relatos aprovados, como a comunidade vê", EstiloLilas.ICONE_BALAO);
    }

    /** Todas as comunidades (explorar, entrar, conversar), como as usuárias veem. */
    public void abrirRedeComunidades() {
        if (painelRedeComunidades == null) {
            painelRedeComunidades = new PainelComunidades(controller.getLogada());
        }
        mostrarPropria(painelRedeComunidades, itemRedeComunidades);
        painelRedeComunidades.recarregar();
    }

    public void abrirVoluntarios() {
        mostrarPropria(new PainelPerfisVoluntarios(), itemVoluntarios);
    }

    public void abrirEstatisticas() {
        mostrarPropria(new PainelEstatisticas(controller.getLogada()), itemEstatisticas);
    }

    public void abrirPerfil() {
        mostrarPropria(new PainelPerfilAdmin(controller, this), itemPerfil);
    }

    public void abrirEditarPerfil() {
        mostrarPropria(new PainelEditarPerfilAdmin(controller, this), itemPerfil);
    }

    /** Botão "Atualizar": recarrega a página aberta e os selos do menu. */
    private void atualizar() {
        if (paginaAtual instanceof Pagina p) {
            p.recarregar();
        } else if (paginaAtual != null && paginaAtual == painelRedeComunidades) {
            painelRedeComunidades.recarregar();
        }
        atualizarContadores();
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

    /** Página que não traz banner próprio: recebe o banner padrão das outras janelas no topo. */
    private void mostrar(JComponent pagina, ItemMenu item, String titulo, String subtitulo, int icone) {
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.setBorder(new EmptyBorder(24, 28, 0, 28));
        topo.add(EstiloLilas.banner(titulo, subtitulo, icone), BorderLayout.CENTER);

        JPanel corpo = new JPanel(new BorderLayout());
        corpo.setOpaque(false);
        corpo.setBorder(new EmptyBorder(10, 28, 20, 28));
        corpo.add(pagina, BorderLayout.CENTER);

        JPanel tela = new JPanel(new BorderLayout());
        tela.setOpaque(false);
        tela.add(topo, BorderLayout.NORTH);
        tela.add(corpo, BorderLayout.CENTER);

        trocarConteudo(tela, pagina, item);
    }

    /** Página que já traz o próprio banner e margens (as mesmas das outras janelas). */
    private void mostrarPropria(JComponent pagina, ItemMenu item) {
        trocarConteudo(pagina, pagina, item);
    }

    private void trocarConteudo(JComponent tela, JComponent pagina, ItemMenu item) {
        paginaAtual = pagina;
        conteudo.removeAll();
        conteudo.add(tela, BorderLayout.CENTER);
        conteudo.revalidate();
        conteudo.repaint();
        if (painelRedeComunidades != null && pagina != painelRedeComunidades) {
            painelRedeComunidades.pausar();
        }
        for (ItemMenu i : new ItemMenu[]{itemVisaoGeral, itemModeracao, itemUsuarias, itemComunidades, itemComunicados, itemFeed,
                itemRedeComunidades, itemVoluntarios, itemEstatisticas, itemPerfil}) {
            i.setSelecionado(i == item);
        }
        atualizarContadores();
    }

    // ------------------------------------------------------------------
    // Montagem
    // ------------------------------------------------------------------

    private JComponent criarMenuLateral() {
        // Mesma barra lateral da tela do aluno: 255 de largura, botões de 44 com 10 de espaço
        JPanel menu = new JPanel(new BorderLayout());
        menu.setBackground(COR_SIDEBAR);
        menu.setPreferredSize(new Dimension(LARGURA_MENU, 0));
        menu.setBorder(new EmptyBorder(24, 16, 22, 16));

        JPanel cabecalho = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        cabecalho.setOpaque(false);
        cabecalho.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecalho.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        cabecalho.add(new LogoRedeLilas(46));
        cabecalho.add(ComponentesAdm.texto("Rede Lilás", Font.BOLD, 21, Color.WHITE));

        itemVisaoGeral = new ItemMenu("Visão geral", COR_MENU, COR_MENU_SOBRE, this::abrirVisaoGeral).comTextoSuave();
        itemModeracao = new ItemMenu("Relatos", COR_MENU, COR_MENU_SOBRE, this::abrirModeracao).comTextoSuave();
        itemUsuarias = new ItemMenu("Usuárias", COR_MENU, COR_MENU_SOBRE, this::abrirUsuarias).comTextoSuave();
        itemComunidades = new ItemMenu("Comunidades", COR_MENU, COR_MENU_SOBRE, this::abrirComunidades).comTextoSuave();
        itemComunicados = new ItemMenu("Comunicados", COR_MENU, COR_MENU_SOBRE, this::abrirComunicados).comTextoSuave();
        itemFeed = new ItemMenu("Feed publicado", COR_MENU, COR_MENU_SOBRE, this::abrirFeed).comTextoSuave();
        itemRedeComunidades = new ItemMenu("Explorar comunidades", COR_MENU, COR_MENU_SOBRE, this::abrirRedeComunidades).comTextoSuave();
        itemVoluntarios = new ItemMenu("Voluntários", COR_MENU, COR_MENU_SOBRE, this::abrirVoluntarios).comTextoSuave();
        itemEstatisticas = new ItemMenu("Estatísticas", COR_MENU, COR_MENU_SOBRE, this::abrirEstatisticas).comTextoSuave();
        itemPerfil = new ItemMenu("Meu perfil", COR_MENU, COR_MENU_SOBRE, this::abrirPerfil).comTextoSuave();
        ItemMenu itemAtualizar = new ItemMenu("Atualizar", COR_MENU, COR_MENU_SOBRE, this::atualizar);
        ItemMenu itemSair = new ItemMenu("Sair", COR_SAIR, COR_SAIR_SOBRE, this::sair);

        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);
        topo.add(cabecalho);
        topo.add(Box.createVerticalStrut(26));

        JPanel navegacao = new JPanel();
        navegacao.setLayout(new BoxLayout(navegacao, BoxLayout.Y_AXIS));
        navegacao.setOpaque(false);
        for (ItemMenu i : new ItemMenu[]{itemVisaoGeral, itemModeracao, itemUsuarias, itemComunidades,
                itemComunicados, itemFeed, itemRedeComunidades, itemVoluntarios, itemEstatisticas, itemPerfil}) {
            navegacao.add(i);
            navegacao.add(Box.createVerticalStrut(10));
        }

        // Em janelas baixas a lista rola, e "Atualizar" e "Sair" ficam sempre visíveis
        javax.swing.JScrollPane rolagem = new javax.swing.JScrollPane(navegacao,
                javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.setBorder(null);
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);

        JPanel base = new JPanel();
        base.setLayout(new BoxLayout(base, BoxLayout.Y_AXIS));
        base.setOpaque(false);
        base.add(itemAtualizar);
        base.add(Box.createVerticalStrut(10));
        base.add(itemSair);

        menu.add(topo, BorderLayout.NORTH);
        menu.add(rolagem, BorderLayout.CENTER);
        menu.add(base, BorderLayout.SOUTH);
        return menu;
    }

    private JComponent criarAreaPrincipal() {
        // Mesmo fundo lilás das outras janelas; cada página traz o seu banner
        conteudo.setBackground(FUNDO);
        return conteudo;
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

    /** Botão do menu lateral: mesmo visual dos botões das outras janelas, com selo de pendências. */
    private static final class ItemMenu extends JComponent {
        private final String texto;
        private final Color fundo;
        private final Color fundoSobre;
        private boolean selecionado;
        private boolean sobre;
        private int contador;
        private Color corTexto = Color.WHITE;

        ItemMenu(String texto, Color fundo, Color fundoSobre, Runnable acao) {
            this.texto = texto;
            this.fundo = fundo;
            this.fundoSobre = fundoSobre;
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(LARGURA_MENU - 32, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(texto);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { acao.run(); }
                @Override public void mouseEntered(MouseEvent e) { sobre = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { sobre = false; repaint(); }
            });
        }

        ItemMenu comTextoSuave() {
            corTexto = COR_TEXTO_MENU;
            return this;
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

            g2.setColor(selecionado ? COR_ATIVO : (sobre ? fundoSobre : fundo));
            g2.fillRoundRect(0, 0, w, h, 14, 14);

            // Selo de pendências (ex.: relatos aguardando)
            int larguraSelo = 0;
            if (contador > 0) {
                String s = contador > 99 ? "99+" : String.valueOf(contador);
                g2.setFont(Tema.fonte(Font.BOLD, 11));
                FontMetrics fb = g2.getFontMetrics();
                int bw = Math.max(22, fb.stringWidth(s) + 12);
                int bh = 20;
                int bx = w - bw - 10;
                int by = (h - bh) / 2;
                g2.setColor(Tema.ACENTO);
                g2.fillRoundRect(bx, by, bw, bh, bh, bh);
                g2.setColor(Color.WHITE);
                g2.drawString(s, bx + (bw - fb.stringWidth(s)) / 2, by + (bh + fb.getAscent() - fb.getDescent()) / 2);
                larguraSelo = bw + 14;
            }

            g2.setFont(Tema.fonte(selecionado ? Font.BOLD : Font.PLAIN, 14));
            g2.setColor(selecionado ? Color.WHITE : corTexto);
            FontMetrics fm = g2.getFontMetrics();
            String t = texto;
            int disponivel = w - 18 - 10 - larguraSelo;
            while (fm.stringWidth(t) > disponivel && t.length() > 3) {
                t = t.substring(0, t.length() - 2) + "…";
                t = t.replace("……", "…");
            }
            g2.drawString(t, 18, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
