package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import controller.ComentarioController;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PainelComentarios extends JPanel {

    private static final Color COR_FUNDO = new Color(248, 243, 252);
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);
    private static final Color COR_TEXTO_TITULO = new Color(59, 13, 96);
    private static final Color COR_TEXTO_SEC = new Color(115, 95, 135);

    private final Usuario usuario;
    private final Relato relato;
    private final HomeView homeView;
    private final ComentarioController comentarioController = new ComentarioController();

    private JPanel listaComentariosPanel;
    private JTextField txtNovoComentario;
    private JCheckBox chkAnonimo;
    private JLabel lblContador;
    private List<Comentario> comentarios = new ArrayList<>();

    public PainelComentarios(Usuario usuario, Relato relato, HomeView homeView) {
        this.usuario = usuario;
        this.relato = relato;
        this.homeView = homeView;

        setLayout(new BorderLayout(0, 14));
        setBackground(COR_FUNDO);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        montarTopo();
        montarCentro();
        montarRodape();
        carregarComentarios();
    }

    private void montarTopo() {
        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);

        // Botão voltar ao feed
        JPanel barraVoltar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barraVoltar.setOpaque(false);
        JButton btnVoltar = new JButton("← Voltar ao Feed");
        btnVoltar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnVoltar.setForeground(COR_PRIMARIA);
        btnVoltar.setContentAreaFilled(false);
        btnVoltar.setBorderPainted(false);
        btnVoltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVoltar.addActionListener(e -> homeView.abrirFeed());
        barraVoltar.add(btnVoltar);

        // Card do Relato Original
        JPanel cardRelato = new JPanel(new BorderLayout(0, 10));
        cardRelato.setBackground(Color.WHITE);
        cardRelato.setBorder(new EmptyBorder(18, 22, 18, 22));
        cardRelato.putClientProperty(FlatClientProperties.STYLE, "arc: 20;");

        JPanel headerRelato = new JPanel(new BorderLayout());
        headerRelato.setOpaque(false);

        String autorNome = (relato != null && !relato.isUsuarioAnonimo() && relato.getAutor() != null)
                ? relato.getAutor().getNome()
                : "Usuária Anônima";
        String dataStr = (relato != null && relato.getData() != null) ? relato.getData().toString() : "Hoje";

        JLabel lblAutor = new JLabel("👤  " + autorNome + "  •  " + dataStr);
        lblAutor.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblAutor.setForeground(COR_TEXTO_TITULO);

        String catTexto = (relato != null && relato.getCategoria() != null)
                ? relato.getCategoria().name().replace("_", " ")
                : "RELATO";
        JLabel tagCat = new JLabel(catTexto);
        tagCat.setFont(new Font("Segoe UI", Font.BOLD, 11));
        tagCat.setForeground(COR_PRIMARIA);
        tagCat.setOpaque(true);
        tagCat.setBackground(new Color(243, 232, 255));
        tagCat.setBorder(new EmptyBorder(4, 10, 4, 10));

        headerRelato.add(lblAutor, BorderLayout.WEST);
        headerRelato.add(tagCat, BorderLayout.EAST);

        JTextArea txtDesc = new JTextArea(relato != null ? relato.getDescricao() : "");
        txtDesc.setEditable(false);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setOpaque(false);
        txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDesc.setForeground(new Color(55, 45, 70));

        cardRelato.add(headerRelato, BorderLayout.NORTH);
        cardRelato.add(txtDesc, BorderLayout.CENTER);

        topo.add(barraVoltar);
        topo.add(Box.createVerticalStrut(8));
        topo.add(cardRelato);

        add(topo, BorderLayout.NORTH);
    }

    private void montarCentro() {
        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);

        lblContador = new JLabel("Comentários");
        lblContador.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblContador.setForeground(COR_TEXTO_TITULO);
        centro.add(lblContador, BorderLayout.NORTH);

        listaComentariosPanel = new JPanel();
        listaComentariosPanel.setLayout(new BoxLayout(listaComentariosPanel, BoxLayout.Y_AXIS));
        listaComentariosPanel.setBackground(COR_FUNDO);

        JScrollPane scroll = new JScrollPane(listaComentariosPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        centro.add(scroll, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    private void montarRodape() {
        JPanel rodape = new JPanel(new BorderLayout(10, 6));
        rodape.setBackground(Color.WHITE);
        rodape.setBorder(new EmptyBorder(12, 16, 12, 16));
        rodape.putClientProperty(FlatClientProperties.STYLE, "arc: 18;");

        chkAnonimo = new JCheckBox("Comentar anonimamente");
        chkAnonimo.setOpaque(false);
        chkAnonimo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkAnonimo.setForeground(COR_TEXTO_SEC);
        rodape.add(chkAnonimo, BorderLayout.NORTH);

        txtNovoComentario = new JTextField();
        txtNovoComentario.setPreferredSize(new Dimension(0, 38));
        txtNovoComentario.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtNovoComentario.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Escreva uma mensagem de apoio...");
        txtNovoComentario.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; margin: 0,12,0,12;");
        txtNovoComentario.addActionListener(e -> enviarComentario());

        JButton btnEnviar = new JButton("Enviar");
        btnEnviar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEnviar.setBackground(COR_PRIMARIA);
        btnEnviar.setForeground(Color.WHITE);
        btnEnviar.setPreferredSize(new Dimension(110, 38));
        btnEnviar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEnviar.putClientProperty(FlatClientProperties.STYLE, "arc: 16; borderWidth: 0; focusWidth: 0;");
        btnEnviar.addActionListener(e -> enviarComentario());

        rodape.add(txtNovoComentario, BorderLayout.CENTER);
        rodape.add(btnEnviar, BorderLayout.EAST);

        add(rodape, BorderLayout.SOUTH);
    }

    private void carregarComentarios() {
        try {
            if (relato != null && relato.getIdRelato() > 0) {
                List<Comentario> doBanco = comentarioController.mostrarComentario(relato.getIdRelato());
                if (doBanco != null && !doBanco.isEmpty()) {
                    comentarios = doBanco;
                    atualizarLista();
                    return;
                }
            }
        } catch (Exception ignored) {
        }

        // Exemplos locais caso o banco não esteja conectado
        comentarios = new ArrayList<>();
        Comentario c1 = new Comentario();
        c1.setTexto("Você não está sozinha! Conte com a gente no campus. 💜");
        c1.setData(LocalDate.now().minusDays(1));
        Aluno a1 = new Aluno();
        a1.setNome("LuaRosa");
        c1.setAutor(a1);

        Comentario c2 = new Comentario();
        c2.setTexto("Estamos juntas, qualquer coisa chama no apoio!");
        c2.setData(LocalDate.now());
        Aluno a2 = new Aluno();
        a2.setNome("SonheSempre");
        c2.setAutor(a2);

        comentarios.add(c1);
        comentarios.add(c2);
        atualizarLista();
    }

    private void enviarComentario() {
        String texto = txtNovoComentario.getText().trim();
        if (texto.isEmpty()) return;

        boolean anonimo = chkAnonimo.isSelected();

        try {
            if (relato != null && usuario != null) {
                comentarioController.adicionarComentario(texto, anonimo, usuario.getIdPessoa(), relato.getIdRelato());
            }
        } catch (Exception ignored) {
        }

        Comentario novo = new Comentario();
        novo.setTexto(texto);
        novo.setAnonimo(anonimo);
        novo.setData(LocalDate.now());
        Aluno autor = new Aluno();
        autor.setNome(usuario != null ? usuario.getNome() : "Você");
        novo.setAutor(autor);

        comentarios.add(0, novo);
        txtNovoComentario.setText("");
        atualizarLista();
    }

    private void atualizarLista() {
        listaComentariosPanel.removeAll();
        lblContador.setText("Comentários (" + comentarios.size() + ")");

        for (Comentario c : comentarios) {
            JPanel card = new JPanel(new BorderLayout(0, 6));
            card.setBackground(Color.WHITE);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));
            card.setBorder(new EmptyBorder(12, 18, 12, 18));
            card.putClientProperty(FlatClientProperties.STYLE, "arc: 16;");

            String nome = (c.isAnonimo() || c.getAutor() == null) ? "Usuária Anônima" : c.getAutor().getNome();
            JLabel lblHeader = new JLabel("👤  " + nome + "  •  " + (c.getData() != null ? c.getData() : "Hoje"));
            lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblHeader.setForeground(COR_TEXTO_TITULO);

            JLabel lblTexto = new JLabel("<html>" + c.getTexto() + "</html>");
            lblTexto.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblTexto.setForeground(new Color(60, 50, 75));

            card.add(lblHeader, BorderLayout.NORTH);
            card.add(lblTexto, BorderLayout.CENTER);

            listaComentariosPanel.add(card);
            listaComentariosPanel.add(Box.createVerticalStrut(8));
        }

        listaComentariosPanel.revalidate();
        listaComentariosPanel.repaint();
    }
}
