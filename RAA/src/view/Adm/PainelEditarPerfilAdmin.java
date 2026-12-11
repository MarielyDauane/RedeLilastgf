package view.Adm;

import controller.AdministradorController;
import model.PerfilAdministrador;
import util.Mensagens;
import util.Tarefa;
import view.Voluntario.EstiloLilas;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Edição do perfil da administradora: nome, e-mail, telefone, bio e troca de senha. */
class PainelEditarPerfilAdmin extends JPanel implements JanelaAdministrador.Pagina {

    private final AdministradorController controller;
    private final JanelaAdministrador janela;

    private final JTextField txtNome = EstiloLilas.campo("Seu nome completo");
    private final JTextField txtEmail = EstiloLilas.campo("seu.email@unifesspa.edu.br");
    private final JTextField txtTelefone = EstiloLilas.campo("(99) 99999-9999");
    private final JTextArea txtBio = new JTextArea(3, 20);
    private final JPasswordField txtSenha = campoSenha("Deixe em branco para manter a atual");
    private final JPasswordField txtConfirmacao = campoSenha("Repita a nova senha");
    private final JButton btnSalvar = EstiloLilas.botaoPrimario("Salvar alterações");

    PainelEditarPerfilAdmin(AdministradorController controller, JanelaAdministrador janela) {
        super(new BorderLayout());
        this.controller = controller;
        this.janela = janela;
        setOpaque(false);

        EstiloLilas.ListaVertical conteudo = EstiloLilas.listaVertical();
        conteudo.add(EstiloLilas.banner("Editar perfil",
                "Atualize seus dados de contato e, se quiser, troque sua senha.", EstiloLilas.ICONE_PESSOA));
        conteudo.add(Box.createVerticalStrut(10));
        conteudo.add(montarCard());
        add(EstiloLilas.rolagem(conteudo), BorderLayout.CENTER);

        recarregar();
    }

    @Override
    public void recarregar() {
        Tarefa.executar(controller::carregarMeuPerfil, this::preencher, e -> Mensagens.erro(this, e));
    }

    private void preencher(PerfilAdministrador p) {
        if (p == null) {
            txtNome.setText(controller.getLogada().getNome());
            txtEmail.setText(controller.getLogada().getEmail());
            return;
        }
        txtNome.setText(p.getNome());
        txtEmail.setText(p.getEmail());
        txtTelefone.setText(p.getTelefone() == null ? "" : p.getTelefone());
        txtBio.setText(p.getBio() == null ? "" : p.getBio());
    }

    private JPanel montarCard() {
        JPanel card = EstiloLilas.card(22);
        card.setLayout(new BorderLayout(0, 18));

        txtBio.setLineWrap(true);
        txtBio.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1;

        // Dados pessoais
        int linha = 0;
        linha = adicionar(form, gbc, linha, 0, 2, "Nome completo", txtNome);
        adicionar(form, gbc, linha, 0, 1, "E-mail", txtEmail);
        linha = adicionar(form, gbc, linha, 1, 1, "Telefone", txtTelefone);
        linha = adicionar(form, gbc, linha, 0, 2, "Sobre você", EstiloLilas.areaTexto(txtBio));

        // Senha
        gbc.gridx = 0;
        gbc.gridy = linha++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(6, 0, 10, 0);
        JLabel tituloSenha = EstiloLilas.tituloSecao("Alterar senha");
        tituloSenha.setFont(EstiloLilas.fonte(Font.BOLD, 16));
        form.add(tituloSenha, gbc);
        adicionar(form, gbc, linha, 0, 1, "Nova senha", txtSenha);
        adicionar(form, gbc, linha, 1, 1, "Confirmar nova senha", txtConfirmacao);

        JButton btnVoltar = EstiloLilas.botaoSecundario("Voltar");
        btnVoltar.addActionListener(e -> janela.abrirPerfil());
        btnSalvar.addActionListener(e -> salvar());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(btnVoltar);
        botoes.add(btnSalvar);

        card.add(form, BorderLayout.CENTER);
        card.add(botoes, BorderLayout.SOUTH);
        return card;
    }

    /** Rótulo em cima, campo embaixo; coluna 0 ou 1, ocupando 1 ou 2 colunas. */
    private int adicionar(JPanel form, GridBagConstraints gbc, int linha, int coluna, int largura,
                          String rotulo, JComponent campo) {
        int margemEsq = coluna == 1 ? 14 : 0;
        gbc.gridx = coluna;
        gbc.gridwidth = largura;
        gbc.gridy = linha;
        gbc.insets = new Insets(0, margemEsq, 4, 0);
        form.add(EstiloLilas.rotulo(rotulo), gbc);
        gbc.gridy = linha + 1;
        gbc.insets = new Insets(0, margemEsq, 14, 0);
        form.add(campo, gbc);
        return linha + 2;
    }

    private void salvar() {
        String nome = txtNome.getText();
        String email = txtEmail.getText();
        String telefone = txtTelefone.getText();
        String bio = txtBio.getText();
        String senha = new String(txtSenha.getPassword());
        String confirmacao = new String(txtConfirmacao.getPassword());

        btnSalvar.setEnabled(false);
        Tarefa.executar(() -> {
            controller.salvarMeuPerfil(nome, email, telefone, bio, senha, confirmacao);
            return true;
        }, ok -> {
            btnSalvar.setEnabled(true);
            Mensagens.info(this, senha.isEmpty() ? "Perfil atualizado com sucesso!"
                    : "Perfil e senha atualizados com sucesso!");
            janela.abrirPerfil();
        }, e -> {
            btnSalvar.setEnabled(true);
            Mensagens.erro(this, e);
        });
    }

    private static JPasswordField campoSenha(String placeholder) {
        JPasswordField campo = new JPasswordField();
        campo.setFont(EstiloLilas.fonte(Font.PLAIN, 13));
        campo.setPreferredSize(new Dimension(0, 38));
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        campo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #FFFFFF; borderColor: #DCCBF0; focusedBorderColor: #7C3AED; "
                        + "showRevealButton: true; margin: 6,12,6,12;");
        return campo;
    }
}
