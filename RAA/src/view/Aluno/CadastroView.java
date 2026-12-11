package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import controller.CampusController;
import controller.CidadeController;
import controller.CursoController;
import controller.UsuarioController;
import model.Campus;
import model.Cidade;
import model.Curso;
import model.TipoUsuario;
import view.Componentes.Botoes;
import view.Componentes.CartaoArredondado;
import view.Componentes.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CadastroView extends JFrame {

    private final UsuarioController usuarioController = new UsuarioController();
    private final CidadeController cidadeController = new CidadeController();
    private final CampusController campusController = new CampusController();
    private final CursoController cursoController = new CursoController();

    private JTextField txtNome;
    private JTextField txtEmail;
    private JTextField txtDataNascimento;
    private JTextField txtCargo;
    private JLabel lblTitulo;
    private JLabel lblSub;
    private JPanel camposDinamicos;
    private JPanel pDataNasc, pSenha, pTipo, pCidade, pCampus, pCurso, pCargo;
    private JPasswordField txtSenha;
    private JComboBox<TipoUsuario> cbTipo;
    private JComboBox<Cidade> cbCidade;
    private JComboBox<Campus> cbCampus;
    private JComboBox<Curso> cbCurso;
    private JButton btnCadastrar;
    private JButton btnVoltar;

    private List<Curso> todosOsCursos = new ArrayList<>();

    public CadastroView() {
        setTitle("Cadastro - Rede Lilás");
        setSize(1020, 710);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        inicializarComponentes();
        montarTela();
        carregarCombos();
        configurarEventos();
        atualizarCamposPorPerfil();
    }

    private void inicializarComponentes() {
        txtNome = criarCampo("Seu nome completo");
        txtEmail = criarCampo("seu.email@unifesspa.edu.br");
        txtDataNascimento = criarCampo("dd/mm/aaaa");
        txtCargo = criarCampo("Ex.: Diretor(a), Coordenador(a)");

        txtSenha = new JPasswordField();
        txtSenha.setPreferredSize(new Dimension(0, 38));
        txtSenha.setFont(Tema.fonte(Font.PLAIN, 14));
        txtSenha.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Crie uma senha");
        txtSenha.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; showRevealButton: true; margin: 0,12,0,12;");

        cbTipo = criarCombo();
        cbTipo.addItem(TipoUsuario.ALUNA);
        cbTipo.addItem(TipoUsuario.ADMINISTRADOR);
        cbTipo.addItem(TipoUsuario.GESTOR);
        cbTipo.addItem(TipoUsuario.VOLUNTARIO);

        cbCidade = criarCombo();
        cbCampus = criarCombo();
        cbCurso = criarCombo();

        btnCadastrar = Botoes.primario("Criar conta", null);
        btnCadastrar.setPreferredSize(new Dimension(0, 42));

        btnVoltar = Botoes.contorno("Já tenho conta (Fazer login)", Tema.PRIMARIA_ESCURA);
        btnVoltar.setPreferredSize(new Dimension(0, 38));
    }

    private JTextField criarCampo(String placeholder) {
        JTextField campo = new JTextField();
        campo.setPreferredSize(new Dimension(0, 38));
        campo.setFont(Tema.fonte(Font.PLAIN, 14));
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        campo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; margin: 0,12,0,12;");
        return campo;
    }

    private <T> JComboBox<T> criarCombo() {
        JComboBox<T> combo = new JComboBox<>();
        combo.setPreferredSize(new Dimension(0, 38));
        combo.setFont(Tema.fonte(Font.PLAIN, 13));
        combo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED;");
        return combo;
    }

    private void montarTela() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Tema.FUNDO_APP);

        PainelMarca lateral = new PainelMarca(350);
        root.add(lateral, BorderLayout.WEST);

        JPanel areaCentral = new JPanel(new GridBagLayout());
        areaCentral.setBackground(Tema.FUNDO_APP);
        areaCentral.setBorder(new EmptyBorder(18, 32, 18, 32));

        CartaoArredondado card = new CartaoArredondado(Tema.BRANCO, null, 24, true);
        card.setPreenchimento(26, 36);
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        lblTitulo = new JLabel("Crie sua conta");
        lblTitulo.setFont(Tema.fonte(Font.BOLD, 24));
        lblTitulo.setForeground(Tema.PRIMARIA_ESCURA);
        card.add(lblTitulo, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(2, 0, 14, 0);
        lblSub = new JLabel("Preencha seus dados institucionais para participar.");
        lblSub.setFont(Tema.fonte(Font.PLAIN, 13));
        lblSub.setForeground(Tema.TEXTO_SUAVE);
        card.add(lblSub, gbc);

        adicionarCampo(card, gbc, "Nome completo", txtNome);
        adicionarCampo(card, gbc, "E-mail institucional", txtEmail);

        pDataNasc = empacotar("Data de nascimento", txtDataNascimento);
        pSenha = empacotar("Senha", txtSenha);
        pTipo = empacotar("Perfil de acesso", cbTipo);
        pCidade = empacotar("Cidade", cbCidade);
        pCampus = empacotar("Campus", cbCampus);
        pCurso = empacotar("Curso", cbCurso);
        pCargo = empacotar("Cargo", txtCargo);

        // Os campos abaixo mudam conforme o perfil escolhido (ver atualizarCamposPorPerfil)
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        camposDinamicos = new JPanel(new GridLayout(0, 2, 14, 12));
        camposDinamicos.setOpaque(false);
        card.add(camposDinamicos, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(8, 0, 10, 0);
        card.add(btnCadastrar, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(btnVoltar, gbc);

        areaCentral.add(card);
        root.add(areaCentral, BorderLayout.CENTER);
        setContentPane(root);
    }

    /** Mostra só os campos que fazem sentido para o perfil selecionado. */
    private void atualizarCamposPorPerfil() {
        TipoUsuario selecionado = (TipoUsuario) cbTipo.getSelectedItem();
        boolean ehAluna = (selecionado == TipoUsuario.ALUNA);
        boolean ehGestor = (selecionado == TipoUsuario.GESTOR);

        camposDinamicos.removeAll();

        if (ehGestor) {
            lblTitulo.setText("Cadastro de gestão institucional");
            lblSub.setText("Informe seu cargo e a cidade onde você atua.");
            camposDinamicos.add(pTipo);
            camposDinamicos.add(pCidade);
            camposDinamicos.add(pCargo);
            camposDinamicos.add(pSenha);
        } else {
            lblTitulo.setText("Crie sua conta");
            lblSub.setText("Preencha seus dados institucionais para participar.");
            camposDinamicos.add(pDataNasc);
            camposDinamicos.add(pSenha);
            camposDinamicos.add(pTipo);
            camposDinamicos.add(pCidade);
            camposDinamicos.add(pCampus);
            camposDinamicos.add(pCurso);
            cbCampus.setEnabled(ehAluna);
            cbCurso.setEnabled(ehAluna);
            txtCargo.setText("");
        }

        camposDinamicos.revalidate();
        camposDinamicos.repaint();
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    private JPanel empacotar(String rotulo, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(rotulo);
        l.setFont(Tema.fonte(Font.BOLD, 13));
        l.setForeground(Tema.PRIMARIA_ESCURA);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void adicionarCampo(JPanel card, GridBagConstraints gbc, String rotulo, JComponent comp) {
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        JLabel l = new JLabel(rotulo);
        l.setFont(Tema.fonte(Font.BOLD, 13));
        l.setForeground(Tema.PRIMARIA_ESCURA);
        card.add(l, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(comp, gbc);
    }

    private void carregarCombos() {
        try {
            List<Cidade> cidades = cidadeController.listarCidades();
            if (cidades != null) {
                for (Cidade c : cidades) cbCidade.addItem(c);
            }

            List<Campus> campi = campusController.listarCampi();
            if (campi != null) {
                for (Campus c : campi) cbCampus.addItem(c);
            }

            List<Curso> cursos = cursoController.listarCursos();
            if (cursos != null) {
                todosOsCursos = cursos;
            }
            filtrarCursosPorCampus();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar listas do banco: " + e.getMessage());
        }
    }

    private void filtrarCursosPorCampus() {
        cbCurso.removeAllItems();
        Campus campusSelecionado = (Campus) cbCampus.getSelectedItem();
        if (campusSelecionado == null) {
            return;
        }

        for (Curso c : todosOsCursos) {
            if (c.getCampus() != null && c.getCampus().getIdCampus() == campusSelecionado.getIdCampus()) {
                cbCurso.addItem(c);
            }
        }
    }

    private void configurarEventos() {
        cbCampus.addActionListener(e -> filtrarCursosPorCampus());

        cbTipo.addActionListener(e -> atualizarCamposPorPerfil());

        btnCadastrar.addActionListener(e -> {
            String nome = txtNome.getText().trim();
            String email = txtEmail.getText().trim();
            String dataNasc = txtDataNascimento.getText().trim();
            String senha = new String(txtSenha.getPassword());
            TipoUsuario tipoSelecionado = (TipoUsuario) cbTipo.getSelectedItem();

            boolean ehAluna = (tipoSelecionado == TipoUsuario.ALUNA);
            boolean ehGestor = (tipoSelecionado == TipoUsuario.GESTOR);
            Cidade cidade = (Cidade) cbCidade.getSelectedItem();
            Curso curso = ehAluna ? (Curso) cbCurso.getSelectedItem() : null;
            String cargo = txtCargo.getText().trim();

            // Gestor institucional não informa data de nascimento, campus nem curso
            if (nome.isEmpty() || email.isEmpty() || senha.isEmpty() || cidade == null || tipoSelecionado == null
                    || (!ehGestor && dataNasc.isEmpty())) {
                JOptionPane.showMessageDialog(this, "Preencha todos os campos obrigatórios.");
                return;
            }

            if (ehAluna && curso == null) {
                JOptionPane.showMessageDialog(this, "Selecione o seu curso.");
                return;
            }

            if (ehGestor && cargo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe o seu cargo.");
                return;
            }

            try {
                boolean ok = usuarioController.inserirUsuario(
                        nome,
                        email,
                        senha,
                        tipoSelecionado.name(),
                        dataNasc,
                        cidade,
                        curso,
                        cargo
                );

                if (ok) {
                    JOptionPane.showMessageDialog(this, "Cadastro realizado com sucesso!");
                    new LoginView().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Não foi possível concluir o cadastro.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Data inválida (use dd/mm/aaaa) ou erro ao cadastrar: " + ex.getMessage());
            }
        });

        btnVoltar.addActionListener(e -> {
            new LoginView().setVisible(true);
            dispose();
        });
    }
}