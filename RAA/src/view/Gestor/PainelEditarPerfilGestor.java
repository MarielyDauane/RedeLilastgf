package view.Gestor;

import controller.CidadeController;
import controller.GestorController;
import model.Cidade;
import model.GestorInstitucional;
import model.Usuario;
import view.Voluntario.EstiloLilas;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Edição dos dados do gestor institucional (nome, e-mail, telefone, cargo e cidade). */
public class PainelEditarPerfilGestor extends JPanel {

    private final Usuario usuario;
    private final HomeGestorView home;
    private final GestorController controller = new GestorController();
    private final CidadeController cidadeController = new CidadeController();

    private JTextField txtNome;
    private JTextField txtEmail;
    private JTextField txtTelefone;
    private JTextField txtCargo;
    private JComboBox<Cidade> cbCidade;

    public PainelEditarPerfilGestor(Usuario usuario, HomeGestorView home) {
        this.usuario = usuario;
        this.home = home;

        setLayout(new BorderLayout());
        setOpaque(false);

        EstiloLilas.ListaVertical conteudo = EstiloLilas.listaVertical();
        conteudo.add(EstiloLilas.banner("Editar perfil",
                "Atualize seus dados de contato, cargo e cidade.", EstiloLilas.ICONE_PESSOA));
        conteudo.add(Box.createVerticalStrut(10));
        conteudo.add(montarCard());

        add(EstiloLilas.tela(conteudo), BorderLayout.CENTER);

        carregarDadosAtuais();
    }

    private JPanel montarCard() {
        JPanel card = EstiloLilas.card(22);
        card.setLayout(new BorderLayout(0, 18));

        txtNome = EstiloLilas.campo("Seu nome completo");
        txtEmail = EstiloLilas.campo("seu.email@unifesspa.edu.br");
        txtTelefone = EstiloLilas.campo("(99) 99999-9999");
        txtCargo = EstiloLilas.campo("Seu cargo na instituição");

        cbCidade = new JComboBox<>();
        cbCidade.setFont(EstiloLilas.fonte(Font.PLAIN, 14));
        cbCidade.setPreferredSize(new Dimension(0, 38));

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
        linha = adicionar(form, gbc, linha, "Cargo", txtCargo);
        adicionar(form, gbc, linha, "Cidade", cbCidade);

        JButton btnVoltar = EstiloLilas.botaoSecundario("Voltar");
        btnVoltar.addActionListener(e -> home.abrirPerfil());

        JButton btnSalvar = EstiloLilas.botaoPrimario("Salvar alterações");
        btnSalvar.addActionListener(e -> salvar());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(btnVoltar);
        botoes.add(btnSalvar);

        card.add(form, BorderLayout.CENTER);
        card.add(botoes, BorderLayout.SOUTH);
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
        List<Cidade> cidades = cidadeController.listarCidades();
        if (cidades != null) {
            for (Cidade c : cidades) {
                cbCidade.addItem(c);
            }
        }

        GestorInstitucional dados = controller.mostrarInfos(usuario.getIdPessoa());

        if (dados == null) {
            txtNome.setText(usuario.getNome());
            txtEmail.setText(usuario.getEmail());
            return;
        }

        txtNome.setText(dados.getNome());
        txtEmail.setText(dados.getEmail());
        txtTelefone.setText(dados.getTelefone() != null ? dados.getTelefone() : "");
        txtCargo.setText(dados.getCargo() != null ? dados.getCargo() : "");

        if (dados.getCidade() != null) {
            for (int i = 0; i < cbCidade.getItemCount(); i++) {
                if (cbCidade.getItemAt(i).getIdCidade() == dados.getCidade().getIdCidade()) {
                    cbCidade.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void salvar() {
        String nome = txtNome.getText().trim();
        String email = txtEmail.getText().trim();
        String telefone = txtTelefone.getText().trim();
        String cargo = txtCargo.getText().trim();
        Cidade cidade = (Cidade) cbCidade.getSelectedItem();

        if (nome.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome e e-mail são obrigatórios.");
            return;
        }
        if (cargo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o seu cargo.");
            return;
        }
        if (cidade == null) {
            JOptionPane.showMessageDialog(this, "Escolha a cidade onde você atua.");
            return;
        }

        controller.atualizarGestor(usuario.getIdPessoa(), nome, email, telefone, cargo, cidade);

        // O DAO não devolve sucesso/erro: confere no banco se a alteração foi gravada
        GestorInstitucional salvo = controller.mostrarInfos(usuario.getIdPessoa());
        boolean ok = salvo != null
                && nome.equals(salvo.getNome())
                && email.equals(salvo.getEmail())
                && salvo.getCidade() != null
                && salvo.getCidade().getIdCidade() == cidade.getIdCidade();

        if (ok) {
            usuario.setNome(nome);
            usuario.setEmail(email);
            JOptionPane.showMessageDialog(this, "Perfil atualizado com sucesso!");
            home.abrirPerfil();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível salvar. Verifique a conexão com o banco ou se o e-mail já está em uso.");
        }
    }
}
