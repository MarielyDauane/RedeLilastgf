package view.Voluntario;

import com.formdev.flatlaf.FlatClientProperties;
import controller.VoluntarioController;
import model.Usuario;
import model.Voluntario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PainelEditarPerfilVoluntario extends JPanel {

    private static final Color COR_FUNDO = new Color(248, 243, 252);
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);
    private static final Color COR_TEXTO_TITULO = new Color(59, 13, 96);

    private final Usuario usuario;
    private final HomeVoluntarioView home;
    private final VoluntarioController controller = new VoluntarioController();

    private JTextField txtNome;
    private JTextField txtEmail;
    private JTextField txtTelefone;
    private JTextArea txtApresentacao;

    public PainelEditarPerfilVoluntario(Usuario usuario, HomeVoluntarioView home) {
        this.usuario = usuario;
        this.home = home;

        setLayout(new GridBagLayout());
        setBackground(COR_FUNDO);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        montarCard();
        carregarDadosAtuais();
    }

    private void montarCard() {
        JPanel card = new JPanel(new BorderLayout(0, 18));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(28, 34, 28, 34));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 24;");

        JLabel titulo = new JLabel("Editar perfil");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(COR_TEXTO_TITULO);
        card.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 4, 0);

        txtNome = criarCampoTexto("Nome completo");
        txtEmail = criarCampoTexto("E-mail");
        txtTelefone = criarCampoTexto("(99) 99999-9999");

        txtApresentacao = new JTextArea(5, 20);
        txtApresentacao.setLineWrap(true);
        txtApresentacao.setWrapStyleWord(true);
        txtApresentacao.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtApresentacao.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane scrollApresentacao = new JScrollPane(txtApresentacao);
        scrollApresentacao.putClientProperty(FlatClientProperties.STYLE, "arc: 14;");

        gbc.gridy = 0;
        form.add(criarLabel("Nome completo"), gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(txtNome, gbc);

        gbc.insets = new Insets(0, 0, 4, 0);
        gbc.gridy = 2;
        form.add(criarLabel("E-mail"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(txtEmail, gbc);

        gbc.insets = new Insets(0, 0, 4, 0);
        gbc.gridy = 4;
        form.add(criarLabel("Telefone"), gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(txtTelefone, gbc);

        gbc.insets = new Insets(0, 0, 4, 0);
        gbc.gridy = 6;
        form.add(criarLabel("Apresentação"), gbc);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(scrollApresentacao, gbc);

        card.add(form, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);

        JButton btnExcluir = new JButton("Excluir minha conta");
        btnExcluir.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnExcluir.setBackground(new Color(254, 226, 226));
        btnExcluir.setForeground(new Color(153, 27, 27));
        btnExcluir.setPreferredSize(new Dimension(180, 40));
        btnExcluir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExcluir.putClientProperty(FlatClientProperties.STYLE, "arc: 18; borderWidth: 0; focusWidth: 0;");
        btnExcluir.addActionListener(e -> excluirConta());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);

        JButton btnVoltar = new JButton("Voltar");
        btnVoltar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnVoltar.setBackground(new Color(240, 235, 248));
        btnVoltar.setForeground(COR_TEXTO_TITULO);
        btnVoltar.setPreferredSize(new Dimension(115, 40));
        btnVoltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVoltar.putClientProperty(FlatClientProperties.STYLE, "arc: 18; borderWidth: 0; focusWidth: 0;");
        btnVoltar.addActionListener(e -> home.abrirPerfil());

        JButton btnSalvar = new JButton("Salvar alterações");
        btnSalvar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSalvar.setBackground(COR_PRIMARIA);
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setPreferredSize(new Dimension(170, 40));
        btnSalvar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSalvar.putClientProperty(FlatClientProperties.STYLE, "arc: 18; borderWidth: 0; focusWidth: 0;");
        btnSalvar.addActionListener(e -> salvar());

        botoes.add(btnVoltar);
        botoes.add(btnSalvar);

        rodape.add(btnExcluir, BorderLayout.WEST);
        rodape.add(botoes, BorderLayout.EAST);
        card.add(rodape, BorderLayout.SOUTH);

        GridBagConstraints gbcMain = new GridBagConstraints();
        gbcMain.fill = GridBagConstraints.BOTH;
        gbcMain.weightx = 1;
        gbcMain.weighty = 1;
        add(card, gbcMain);
    }

    private void carregarDadosAtuais() {
        Voluntario dados = controller.mostrarInfos(usuario.getIdPessoa());

        if (dados != null) {
            txtNome.setText(dados.getNome());
            txtEmail.setText(dados.getEmail());
            txtTelefone.setText(dados.getContato() != null ? dados.getContato() : "");
            txtApresentacao.setText(dados.getBiografia() != null ? dados.getBiografia() : "");
        } else {
            txtNome.setText(usuario.getNome());
            txtEmail.setText(usuario.getEmail());
        }
    }

    private void salvar() {
        String nome = txtNome.getText().trim();
        String email = txtEmail.getText().trim();

        if (nome.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome e e-mail são obrigatórios.");
            return;
        }

        boolean ok = controller.atualizarVoluntario(
                usuario.getIdPessoa(),
                nome,
                email,
                txtTelefone.getText().trim(),
                txtApresentacao.getText().trim()
        );

        if (ok) {
            usuario.setNome(nome);
            usuario.setEmail(email);
            JOptionPane.showMessageDialog(this, "Perfil atualizado com sucesso!");
            home.abrirPerfil();
        } else {
            JOptionPane.showMessageDialog(this, "Não foi possível atualizar. O e-mail pode já estar em uso.");
        }
    }

    private void excluirConta() {
        int op = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir sua conta?\nSeus comunicados também serão apagados.",
                "Excluir conta", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (op != JOptionPane.YES_OPTION) {
            return;
        }

        if (controller.deletarVoluntario(usuario.getIdPessoa())) {
            JOptionPane.showMessageDialog(this, "Sua conta foi excluída.");
            home.sair();
        } else {
            JOptionPane.showMessageDialog(this, "Não foi possível excluir a conta.");
        }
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

