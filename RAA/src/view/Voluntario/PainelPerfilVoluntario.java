package view.Voluntario;

import com.formdev.flatlaf.FlatClientProperties;
import controller.ComunicadoController;
import controller.VoluntarioController;
import model.Comunicado;
import model.Usuario;
import model.Voluntario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PainelPerfilVoluntario extends JPanel {

    private static final Color COR_FUNDO = new Color(248, 243, 252);
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);
    private static final Color COR_TEXTO_TITULO = new Color(59, 13, 96);
    private static final Color COR_TEXTO_SEC = new Color(115, 95, 135);

    private final Usuario usuario;
    private final HomeVoluntarioView home;
    private final VoluntarioController voluntarioController = new VoluntarioController();
    private final ComunicadoController comunicadoController = new ComunicadoController();

    private JPanel painelLista;

    public PainelPerfilVoluntario(Usuario usuario, HomeVoluntarioView home) {
        this.usuario = usuario;
        this.home = home;

        setLayout(new BorderLayout(0, 18));
        setBackground(COR_FUNDO);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        Voluntario dados = voluntarioController.mostrarInfos(usuario.getIdPessoa());

        add(montarCardPerfil(dados), BorderLayout.NORTH);
        add(montarSecaoComunicados(), BorderLayout.CENTER);

        carregarComunicados();
    }

    private JPanel montarCardPerfil(Voluntario dados) {
        JPanel card = new JPanel(new BorderLayout(24, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(24, 28, 24, 28));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 24;");

        String nome = dados != null ? dados.getNome() : usuario.getNome();
        String email = dados != null ? dados.getEmail() : usuario.getEmail();
        String telefone = dados != null && dados.getContato() != null && !dados.getContato().isEmpty()
                ? dados.getContato() : "Não informado";
        String apresentacao = dados != null && dados.getBiografia() != null && !dados.getBiografia().isEmpty()
                ? dados.getBiografia() : "Nenhuma apresentação ainda. Clique em \"Editar perfil\" para escrever a sua.";

        AvatarInicial avatar = new AvatarInicial(nome, 90);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel lblTitulo = new JLabel("Meu perfil");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitulo.setForeground(COR_PRIMARIA);

        JLabel lblNome = new JLabel(nome);
        lblNome.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblNome.setForeground(COR_TEXTO_TITULO);

        JLabel lblContato = new JLabel("Informações de contato");
        lblContato.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblContato.setForeground(COR_TEXTO_TITULO);

        JLabel lblEmail = new JLabel("E-mail: " + email);
        lblEmail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblEmail.setForeground(COR_TEXTO_SEC);

        JLabel lblTelefone = new JLabel("Telefone: " + telefone);
        lblTelefone.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTelefone.setForeground(COR_TEXTO_SEC);

        JLabel lblApresentacaoTitulo = new JLabel("Apresentação");
        lblApresentacaoTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblApresentacaoTitulo.setForeground(COR_TEXTO_TITULO);

        JTextArea txtApresentacao = new JTextArea(apresentacao);
        txtApresentacao.setEditable(false);
        txtApresentacao.setLineWrap(true);
        txtApresentacao.setWrapStyleWord(true);
        txtApresentacao.setOpaque(false);
        txtApresentacao.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtApresentacao.setForeground(COR_TEXTO_SEC);
        txtApresentacao.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (JComponent c : new JComponent[]{lblTitulo, lblNome, lblContato, lblEmail, lblTelefone, lblApresentacaoTitulo}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        info.add(lblTitulo);
        info.add(lblNome);
        info.add(Box.createVerticalStrut(14));
        info.add(lblContato);
        info.add(Box.createVerticalStrut(4));
        info.add(lblEmail);
        info.add(lblTelefone);
        info.add(Box.createVerticalStrut(14));
        info.add(lblApresentacaoTitulo);
        info.add(Box.createVerticalStrut(4));
        info.add(txtApresentacao);

        JPanel botoes = new JPanel();
        botoes.setLayout(new BoxLayout(botoes, BoxLayout.Y_AXIS));
        botoes.setOpaque(false);

        JButton btnEditar = criarBotao("Editar perfil", true);
        btnEditar.addActionListener(e -> home.abrirEditarPerfil());

        JButton btnPublicar = criarBotao("Publicar comunicado", false);
        btnPublicar.addActionListener(e -> home.abrirPublicarComunicado());

        botoes.add(btnEditar);
        botoes.add(Box.createVerticalStrut(10));
        botoes.add(btnPublicar);

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.setOpaque(false);
        esquerda.add(avatar, BorderLayout.NORTH);

        card.add(esquerda, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(botoes, BorderLayout.EAST);

        return card;
    }

    private JPanel montarSecaoComunicados() {
        JPanel secao = new JPanel(new BorderLayout(0, 10));
        secao.setOpaque(false);

        JLabel titulo = new JLabel("Meus comunicados");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(COR_TEXTO_TITULO);
        secao.add(titulo, BorderLayout.NORTH);

        painelLista = new JPanel();
        painelLista.setLayout(new BoxLayout(painelLista, BoxLayout.Y_AXIS));
        painelLista.setBackground(COR_FUNDO);

        JScrollPane scroll = new JScrollPane(painelLista);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        secao.add(scroll, BorderLayout.CENTER);

        return secao;
    }

    private void carregarComunicados() {
        painelLista.removeAll();

        List<Comunicado> lista = comunicadoController.listarPorAutor(usuario.getIdPessoa());

        if (lista.isEmpty()) {
            JLabel vazio = new JLabel("Você ainda não publicou nenhum comunicado.");
            vazio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            vazio.setForeground(COR_TEXTO_SEC);
            painelLista.add(vazio);
        }

        for (Comunicado c : lista) {
            painelLista.add(criarCardComunicado(c));
            painelLista.add(Box.createVerticalStrut(10));
        }

        painelLista.revalidate();
        painelLista.repaint();
    }

    private JPanel criarCardComunicado(Comunicado c) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        card.setBorder(new EmptyBorder(14, 20, 14, 20));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 18;");

        String data = c.getDataPublicacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        JLabel lblTitulo = new JLabel(c.getTitulo() + "  •  " + data);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitulo.setForeground(COR_TEXTO_TITULO);

        JLabel tag = new JLabel("PUBLICADO");
        tag.setFont(new Font("Segoe UI", Font.BOLD, 11));
        tag.setForeground(COR_PRIMARIA);
        tag.setOpaque(true);
        tag.setBackground(new Color(243, 232, 255));
        tag.setBorder(new EmptyBorder(4, 10, 4, 10));

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(lblTitulo, BorderLayout.WEST);
        topo.add(tag, BorderLayout.EAST);

        JTextArea txtConteudo = new JTextArea(c.getConteudo());
        txtConteudo.setEditable(false);
        txtConteudo.setLineWrap(true);
        txtConteudo.setWrapStyleWord(true);
        txtConteudo.setOpaque(false);
        txtConteudo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtConteudo.setForeground(new Color(55, 45, 70));

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnExcluir.setForeground(new Color(153, 27, 27));
        btnExcluir.setContentAreaFilled(false);
        btnExcluir.setBorderPainted(false);
        btnExcluir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExcluir.addActionListener(e -> excluir(c));

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rodape.setOpaque(false);
        rodape.add(btnExcluir);

        card.add(topo, BorderLayout.NORTH);
        card.add(txtConteudo, BorderLayout.CENTER);
        card.add(rodape, BorderLayout.SOUTH);

        return card;
    }

    private void excluir(Comunicado c) {
        int op = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir este comunicado?",
                "Excluir comunicado", JOptionPane.YES_NO_OPTION);

        if (op != JOptionPane.YES_OPTION) {
            return;
        }

        boolean ok = comunicadoController.excluirComunicado(c.getId(), usuario.getIdPessoa(), usuario.getTipo());

        if (ok) {
            carregarComunicados();
        } else {
            JOptionPane.showMessageDialog(this, "Não foi possível excluir o comunicado.");
        }
    }

    private JButton criarBotao(String texto, boolean principal) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(180, 40));
        btn.setMaximumSize(new Dimension(180, 40));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 18; borderWidth: 0; focusWidth: 0;");
        if (principal) {
            btn.setBackground(COR_PRIMARIA);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(new Color(240, 235, 248));
            btn.setForeground(COR_TEXTO_TITULO);
        }
        return btn;
    }

    private static class AvatarInicial extends JComponent {
        private final String inicial;

        AvatarInicial(String nome, int tamanho) {
            this.inicial = (nome != null && !nome.isEmpty()) ? nome.substring(0, 1).toUpperCase() : "V";
            setPreferredSize(new Dimension(tamanho, tamanho));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(237, 226, 252));
            g2.fillOval(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(124, 58, 237));
            g2.setFont(new Font("Segoe UI", Font.BOLD, getWidth() / 2));
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(inicial)) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(inicial, x, y);
            g2.dispose();
        }
    }
}
