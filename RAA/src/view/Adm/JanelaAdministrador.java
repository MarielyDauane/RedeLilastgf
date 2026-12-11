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
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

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
    private static final Color COR_SIDEBAR = new Color(88, 38, 110);
    private static final Color COR_MENU = new Color(110, 56, 133);
    private static final Color COR_MENU_SOBRE = new Color(122, 62, 148);
    private static final Color COR_ATIVO = new Color(124, 51, 207);
    private static final Color COR_SAIR = new Color(122, 35, 85);
    private static final Color COR_SAIR_SOBRE = new Color(140, 45, 100);
    private static final Color FUNDO = new Color(242, 234, 251);
    private static final Color ROXO_ESCURO = new Color(59, 13, 96);
    private static final Color TEXTO_SEC = new Color(115, 95, 135);
    private static final int LARGURA_MENU = 200;

    private final AdministradorController controller;

    private final JPanel conteudo = new JPanel(new BorderLayout());
    private final JLabel lblTitulo = ComponentesAdm.texto("", Font.BOLD, 22, ROXO_ESCURO);
    private final JLabel lblSubtitulo = ComponentesAdm.texto("", Font.PLAIN, 13, TEXTO_SEC);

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

    public void abrirPerfil() {
        mostrar(new PainelPerfilAdmin(controller, this), itemPerfil,
                "Meu perfil", "Seus dados e sua atuação na moderação");
    }

    public void abrirEditarPerfil() {
        mostrar(new PainelEditarPerfilAdmin(controller, this), itemPerfil,
                "Editar perfil", "Atualize seus dados de contato e sua senha");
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
                itemRedeComunidades, itemVoluntarios, itemEstatisticas, itemPerfil}) {
            i.setSelecionado(i == item);
        }
        atualizarContadores();
    }

    // ------------------------------------------------------------------
    // Montagem
    // ------------------------------------------------------------------

    private JComponent criarMenuLateral() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(COR_SIDEBAR);
        menu.setPreferredSize(new Dimension(LARGURA_MENU, 0));
        menu.setBorder(new EmptyBorder(22, 12, 18, 12));

        // Marca (igual às outras janelas)
        JPanel cabecalho = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        cabecalho.setOpaque(false);
        cabecalho.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        cabecalho.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecalho.add(new LogoRedeLilas(40));
        cabecalho.add(ComponentesAdm.texto("Rede Lilás", Font.BOLD, 20, Color.WHITE));

        itemVisaoGeral = new ItemMenu("Visão geral", COR_MENU, COR_MENU_SOBRE, this::abrirVisaoGeral);
        itemModeracao = new ItemMenu("Relatos", COR_MENU, COR_MENU_SOBRE, this::abrirModeracao);
        itemUsuarias = new ItemMenu("Usuárias", COR_MENU, COR_MENU_SOBRE, this::abrirUsuarias);
        itemComunidades = new ItemMenu("Comunidades", COR_MENU, COR_MENU_SOBRE, this::abrirComunidades);
        itemComunicados = new ItemMenu("Comunicados", COR_MENU, COR_MENU_SOBRE, this::abrirComunicados);
        itemFeed = new ItemMenu("Feed publicado", COR_MENU, COR_MENU_SOBRE, this::abrirFeed);
        itemRedeComunidades = new ItemMenu("Explorar comunidades", COR_MENU, COR_MENU_SOBRE, this::abrirRedeComunidades);
        itemVoluntarios = new ItemMenu("Voluntários", COR_MENU, COR_MENU_SOBRE, this::abrirVoluntarios);
        itemEstatisticas = new ItemMenu("Estatísticas", COR_MENU, COR_MENU_SOBRE, this::abrirEstatisticas);
        itemPerfil = new ItemMenu("Meu perfil", COR_MENU, COR_MENU_SOBRE, this::abrirPerfil);
        ItemMenu itemSair = new ItemMenu("Sair", COR_SAIR, COR_SAIR_SOBRE, this::sair);

        menu.add(cabecalho);
        menu.add(Box.createVerticalStrut(26));
        for (ItemMenu i : new ItemMenu[]{itemVisaoGeral, itemModeracao, itemUsuarias, itemComunidades,
                itemComunicados, itemFeed, itemRedeComunidades, itemVoluntarios, itemEstatisticas, itemPerfil}) {
            menu.add(i);
            menu.add(Box.createVerticalStrut(8));
        }
        menu.add(Box.createVerticalGlue());
        menu.add(itemSair);
        return menu;
    }

    private JComponent criarAreaPrincipal() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(FUNDO);

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setBorder(new EmptyBorder(22, 28, 4, 0));
        textos.add(lblTitulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(lblSubtitulo);

        String hoje = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("pt-BR")));
        JLabel data = ComponentesAdm.texto(hoje.substring(0, 1).toUpperCase() + hoje.substring(1),
                Font.PLAIN, 13, TEXTO_SEC);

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
        conteudo.setBorder(new EmptyBorder(14, 28, 24, 28));

        area.add(cabecalho, BorderLayout.NORTH);
        area.add(conteudo, BorderLayout.CENTER);
        return area;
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

        ItemMenu(String texto, Color fundo, Color fundoSobre, Runnable acao) {
            this.texto = texto;
            this.fundo = fundo;
            this.fundoSobre = fundoSobre;
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(LARGURA_MENU - 24, 40));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(texto);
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

            g2.setColor(selecionado ? COR_ATIVO : (sobre ? fundoSobre : fundo));
            g2.fillRoundRect(0, 0, w, h, 12, 12);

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

            g2.setFont(Tema.fonte(selecionado ? Font.BOLD : Font.PLAIN, 13));
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            String t = texto;
            int disponivel = w - 14 - 10 - larguraSelo;
            while (fm.stringWidth(t) > disponivel && t.length() > 3) {
                t = t.substring(0, t.length() - 2) + "…";
                t = t.replace("……", "…");
            }
            g2.drawString(t, 14, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
