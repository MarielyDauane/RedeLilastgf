package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import controller.RelatoController;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

public class PainelPublicarRelato extends JPanel {

    private static final Color COR_FUNDO = new Color(248, 243, 252);
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);
    private static final Color COR_TEXTO_TITULO = new Color(59, 13, 96);
    private static final Color COR_TEXTO_SEC = new Color(115, 95, 135);

    private final Usuario usuario;
    private final HomeView homeView;
    private final RelatoController relatoController = new RelatoController();

    private JTextField txtTitulo;
    private JTextField txtLocal;
    private JComboBox<String> cbCategoria;
    private JTextArea txtRelato;
    private JCheckBox chkAnonimo;

    public PainelPublicarRelato(Usuario usuario, HomeView homeView) {
        this.usuario = usuario;
        this.homeView = homeView;

        setLayout(new GridBagLayout());
        setBackground(COR_FUNDO);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        montarCard();
    }

    private void montarCard() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(28, 34, 28, 34));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 24;");

        // Cabeçalho
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel titulo = new JLabel("✎ Compartilhe sua história 💜");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(COR_TEXTO_TITULO);

        JLabel subtitulo = new JLabel("Seu relato pode ajudar outras pessoas. Você pode publicar anonimamente se preferir.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(COR_TEXTO_SEC);

        header.add(titulo);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitulo);
        card.add(header, BorderLayout.NORTH);

        // Formulário
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // Linha Título + Local
        JPanel linhaDupla = new JPanel(new GridLayout(1, 2, 16, 0));
        linhaDupla.setOpaque(false);

        JPanel pTitulo = new JPanel(new BorderLayout(0, 4));
        pTitulo.setOpaque(false);
        pTitulo.add(criarLabel("Título do relato"), BorderLayout.NORTH);
        txtTitulo = criarCampoTexto("Ex: Situação no bloco de aulas");
        pTitulo.add(txtTitulo, BorderLayout.CENTER);

        JPanel pLocal = new JPanel(new BorderLayout(0, 4));
        pLocal.setOpaque(false);
        pLocal.add(criarLabel("Local / Campus"), BorderLayout.NORTH);
        txtLocal = criarCampoTexto("Ex: Campus II - Folha 17");
        pLocal.add(txtLocal, BorderLayout.CENTER);

        linhaDupla.add(pTitulo);
        linhaDupla.add(pLocal);
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(linhaDupla, gbc);

        // Categoria
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(criarLabel("Categoria"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        cbCategoria = new JComboBox<>(new String[]{
                "ASSÉDIO MORAL",
                "ASSÉDIO SEXUAL",
                "DISCRIMINAÇÃO",
                "OPRESSÃO",
                "OUTRO"
        });
        cbCategoria.setPreferredSize(new Dimension(0, 38));
        cbCategoria.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbCategoria.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED;");
        form.add(cbCategoria, gbc);

        // Área de Texto
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(criarLabel("Seu relato"), gbc);

        gbc.gridy++;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 12, 0);
        txtRelato = new JTextArea(6, 40);
        txtRelato.setLineWrap(true);
        txtRelato.setWrapStyleWord(true);
        txtRelato.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtRelato.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Escreva seu relato aqui...");

        JScrollPane scroll = new JScrollPane(txtRelato);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 212, 240)));
        form.add(scroll, gbc);

        // Checkbox Anonimato
        gbc.gridy++;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 4, 0);
        chkAnonimo = new JCheckBox("Publicar anonimamente");
        chkAnonimo.setOpaque(false);
        chkAnonimo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        chkAnonimo.setForeground(COR_TEXTO_TITULO);
        form.add(chkAnonimo, gbc);

        card.add(form, BorderLayout.CENTER);

        // Rodapé: Aviso de moderação + Cancelar + Publicar relato
        JPanel rodape = new JPanel(new BorderLayout(16, 0));
        rodape.setOpaque(false);

        JPanel boxAviso = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        boxAviso.setBackground(new Color(243, 232, 255));
        boxAviso.putClientProperty(FlatClientProperties.STYLE, "arc: 14;");
        JLabel lblAviso = new JLabel("ⓘ  Seu relato passará por uma análise antes de ser publicado.");
        lblAviso.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAviso.setForeground(COR_TEXTO_TITULO);
        boxAviso.add(lblAviso);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCancelar.setBackground(new Color(240, 235, 248));
        btnCancelar.setForeground(COR_TEXTO_TITULO);
        btnCancelar.setPreferredSize(new Dimension(115, 40));
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancelar.putClientProperty(FlatClientProperties.STYLE, "arc: 18; borderWidth: 0; focusWidth: 0;");
        btnCancelar.addActionListener(e -> homeView.abrirFeed());

        JButton btnPublicar = new JButton("Publicar relato");
        btnPublicar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnPublicar.setBackground(COR_PRIMARIA);
        btnPublicar.setForeground(Color.WHITE);
        btnPublicar.setPreferredSize(new Dimension(150, 40));
        btnPublicar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPublicar.putClientProperty(FlatClientProperties.STYLE, "arc: 18; borderWidth: 0; focusWidth: 0;");
        btnPublicar.addActionListener(e -> publicar());

        botoes.add(btnCancelar);
        botoes.add(btnPublicar);

        rodape.add(boxAviso, BorderLayout.WEST);
        rodape.add(botoes, BorderLayout.EAST);

        card.add(rodape, BorderLayout.SOUTH);

        GridBagConstraints gbcMain = new GridBagConstraints();
        gbcMain.fill = GridBagConstraints.BOTH;
        gbcMain.weightx = 1;
        gbcMain.weighty = 1;
        add(card, gbcMain);
    }

    private void publicar() {
        String titulo = txtTitulo.getText().trim();
        String local = txtLocal.getText().trim();
        String descricao = txtRelato.getText().trim();

        if (titulo.isEmpty() || descricao.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha pelo menos o título e o texto do relato.");
            return;
        }

        if (local.isEmpty()) {
            local = "UNIFESSPA - Marabá";
        }

        String categoriaEnum = cbCategoria.getSelectedItem().toString()
                .replace("ASSÉDIO", "ASSEDIO")
                .replace("DISCRIMINAÇÃO", "DISCRIMINACAO")
                .replace("OPRESSÃO", "OPRESSAO")
                .replace(" ", "_");

        try {
            relatoController.criarRelato(
                    titulo,
                    descricao,
                    local,
                    chkAnonimo.isSelected(),
                    categoriaEnum,
                    usuario != null ? usuario.getIdPessoa() : 1
            );
        } catch (Exception ignored) {
        }

        // Também adiciona na lista em memória para visualização imediata na aba "Meus Relatos"
        Relato relato = new Relato();
        relato.setIdRelato(GerenciadorRelatos.relatos.size() + 1);
        relato.setTitulo(titulo);
        relato.setDescricao(descricao);
        relato.setLocal(local);
        relato.setUsuarioAnonimo(chkAnonimo.isSelected());
        relato.setCategoria(CategoriaRelato.valueOf(categoriaEnum));
        relato.setStatus(StatusRelato.PENDENTE);
        relato.setData(LocalDate.now());
        GerenciadorRelatos.relatos.add(relato);

        JOptionPane.showMessageDialog(this, "Relato enviado para análise com sucesso! 💜");
        homeView.abrirFeed();
    }

    private JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(COR_TEXTO_TITULO);
        return lbl;
    }

    private JTextField criarCampoTexto(String placeholder) {
        JTextField campo = new JTextField();
        campo.setPreferredSize(new Dimension(0, 38));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        campo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; margin: 0,10,0,10;");
        return campo;
    }
}