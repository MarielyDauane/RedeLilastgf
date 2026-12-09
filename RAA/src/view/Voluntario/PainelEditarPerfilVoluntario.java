package view.Voluntario;

import controller.VoluntarioController;
import model.Usuario;
import model.Voluntario;

import javax.swing.*;
import java.awt.*;

public class PainelEditarPerfilVoluntario extends JPanel {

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

        setLayout(new BorderLayout());
        setOpaque(false);

        EstiloLilas.ListaVertical conteudo = EstiloLilas.listaVertical();
        conteudo.add(EstiloLilas.banner("Editar perfil",
                "Atualize seus dados de contato e sua apresentação.", EstiloLilas.ICONE_PESSOA));
        conteudo.add(Box.createVerticalStrut(10));
        conteudo.add(montarCard());

        add(EstiloLilas.tela(conteudo), BorderLayout.CENTER);

        carregarDadosAtuais();
    }

    private JPanel montarCard() {
        JPanel card = EstiloLilas.card(22);
        card.setLayout(new BorderLayout(0, 18));

        // campos à direita
        txtNome = EstiloLilas.campo("Seu nome completo");
        txtEmail = EstiloLilas.campo("seu.email@unifesspa.edu.br");
        txtTelefone = EstiloLilas.campo("(99) 99999-9999");
        txtApresentacao = new JTextArea(5, 20);
        JScrollPane scrollApresentacao = EstiloLilas.areaTexto(txtApresentacao);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int linha = 0;
        linha = adicionar(form, gbc, linha, "Nome completo", txtNome);
        linha = adicionar(form, gbc, linha, "E-mail", txtEmail);
        linha = adicionar(form, gbc, linha, "Telefone", txtTelefone);
        adicionar(form, gbc, linha, "Apresentação", scrollApresentacao);

        JPanel corpo = new JPanel(new BorderLayout(28, 0));
        corpo.setOpaque(false);
        corpo.add(form, BorderLayout.CENTER);

        // botões do rodapé
        JButton btnExcluir = EstiloLilas.botaoPerigo("Excluir minha conta");
        btnExcluir.addActionListener(e -> excluirConta());

        JButton btnVoltar = EstiloLilas.botaoSecundario("Voltar");
        btnVoltar.addActionListener(e -> home.abrirPerfil());

        JButton btnSalvar = EstiloLilas.botaoPrimario("Salvar alterações");
        btnSalvar.addActionListener(e -> salvar());

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        direita.setOpaque(false);
        direita.add(btnVoltar);
        direita.add(btnSalvar);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(btnExcluir, BorderLayout.WEST);
        rodape.add(direita, BorderLayout.EAST);

        card.add(corpo, BorderLayout.CENTER);
        card.add(rodape, BorderLayout.SOUTH);
        return card;
    }

    // rótulo + campo, um embaixo do outro
    private int adicionar(JPanel form, GridBagConstraints gbc, int linha, String rotulo, JComponent campo) {
        gbc.gridy = linha;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(EstiloLilas.rotulo(rotulo), gbc);

        gbc.gridy = linha + 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        form.add(campo, gbc);
        return linha + 2;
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
            JOptionPane.showMessageDialog(this, "Não foi possível salvar. Verifique a conexão com o banco ou se o e-mail já está em uso.");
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
}