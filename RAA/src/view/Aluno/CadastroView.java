package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import controller.CampusController;
import controller.CidadeController;
import controller.CursoController;
import controller.UsuarioController;

import model.Campus;
import model.Cidade;
import model.Curso;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CadastroView extends JFrame {

    // Paleta Rede Lilás
    private static final Color COR_SIDEBAR = new Color(91, 44, 111);      // Roxo escuro lateral
    private static final Color COR_FUNDO = new Color(248, 243, 252);      // Lilás bem claro
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);    // Roxo vibrante botões
    private static final Color COR_TEXTO_TITULO = new Color(59, 13, 96);  // Roxo profundo título
    private static final Color COR_TEXTO_SEC = new Color(115, 95, 135);   // Roxo acinzentado

    private final UsuarioController usuarioController = new UsuarioController();
    private final CampusController campusController = new CampusController();
    private final CidadeController cidadeController = new CidadeController();
    private final CursoController cursoController = new CursoController();

    private final List<Campus> todosCampi = new ArrayList<>();
    private final List<Curso> todosCursos = new ArrayList<>();

    private JTextField txtNome;
    private JTextField txtEmail;
    private JTextField txtNascimento;

    private JPasswordField txtSenha;
    private JPasswordField txtConfirmarSenha;

    private JComboBox<Campus> cbCampus;
    private JComboBox<Cidade> cbCidade;
    private JComboBox<Curso> cbCurso;

    private JRadioButton rbAluna;
    private JRadioButton rbVoluntario;
    private JRadioButton rbGestor;
    private JRadioButton rbAdministrador;
    private JCheckBox chkTermos;

    private JButton btnCadastrar;
    private JButton btnVoltar;

    public CadastroView() {
        configurarJanela();
        inicializarComponentes();
        montarTela();

        carregarCidades();
        carregarCampi();
        carregarCursos();
        filtrarCursosPorCampus();

        configurarEventos();
    }

    private void configurarJanela() {
        setTitle("Cadastro - Rede Lilás");
        setSize(1020, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void inicializarComponentes() {
        txtNome = criarCampoTexto("Nome completo");
        txtEmail = criarCampoTexto("E-mail");
        txtNascimento = criarCampoTexto("dd/mm/aaaa");

        txtSenha = criarCampoSenha("Senha");
        txtConfirmarSenha = criarCampoSenha("Confirmar senha");

        cbCidade = criarComboBox();
        cbCampus = criarComboBox();
        cbCurso = criarComboBox();

        rbAluna = new JRadioButton("Aluna");
        rbVoluntario = new JRadioButton("Voluntário");
        rbGestor = new JRadioButton("Gestor");
        rbAdministrador = new JRadioButton("Administrador");

        for (JRadioButton rb : new JRadioButton[]{rbAluna, rbVoluntario, rbGestor, rbAdministrador}) {
            rb.setOpaque(false);
            rb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            rb.setForeground(COR_TEXTO_TITULO);
        }

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbAluna);
        grupo.add(rbVoluntario);
        grupo.add(rbGestor);
        grupo.add(rbAdministrador);
        rbAluna.setSelected(true);

        chkTermos = new JCheckBox("<html>Eu aceito os <u>Termos de Uso</u> e a <u>Política de Privacidade</u>.</html>");
        chkTermos.setOpaque(false);
        chkTermos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkTermos.setForeground(COR_TEXTO_SEC);
        chkTermos.setSelected(true);

        btnCadastrar = new JButton("Criar minha conta");
        btnCadastrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCadastrar.setBackground(COR_PRIMARIA);
        btnCadastrar.setForeground(Color.WHITE);
        btnCadastrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCadastrar.putClientProperty(FlatClientProperties.STYLE, "arc: 20; borderWidth: 0; focusWidth: 0;");

        btnVoltar = new JButton("← Voltar ao Login");
        btnVoltar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnVoltar.setForeground(Color.WHITE);
        btnVoltar.setBackground(new Color(112, 58, 136));
        btnVoltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVoltar.putClientProperty(FlatClientProperties.STYLE, "arc: 16; borderWidth: 0; focusWidth: 0;");
    }

    private JTextField criarCampoTexto(String placeholder) {
        JTextField campo = new JTextField();
        campo.setPreferredSize(new Dimension(260, 38));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        campo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; margin: 0,10,0,10;");
        return campo;
    }

    private JPasswordField criarCampoSenha(String placeholder) {
        JPasswordField campo = new JPasswordField();
        campo.setPreferredSize(new Dimension(260, 38));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        campo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; showRevealButton: true; margin: 0,10,0,10;");
        return campo;
    }

    private <T> JComboBox<T> criarComboBox() {
        JComboBox<T> combo = new JComboBox<>();
        combo.setPreferredSize(new Dimension(260, 38));
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED;");
        return combo;
    }

    private JLabel criarLabelCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(COR_TEXTO_TITULO);
        return lbl;
    }

    private void montarTela() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(COR_FUNDO);

        // --- SIDEBAR ESQUERDA ---
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(COR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(30, 20, 30, 20));

        JPanel topoSidebar = new JPanel();
        topoSidebar.setLayout(new BoxLayout(topoSidebar, BoxLayout.Y_AXIS));
        topoSidebar.setOpaque(false);

        JPanel logoCirculo = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(233, 213, 255));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoCirculo.setOpaque(false);
        logoCirculo.setPreferredSize(new Dimension(88, 88));
        logoCirculo.setMaximumSize(new Dimension(88, 88));
        logoCirculo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel iconeLogo = new JLabel("💜");
        iconeLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 34));
        logoCirculo.add(iconeLogo);

        JLabel lblMarca = new JLabel("Rede Lilás");
        lblMarca.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblMarca.setForeground(Color.WHITE);
        lblMarca.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSlogan = new JLabel("<html><center>Um espaço de acolhimento,<br>escuta e apoio.</center></html>");
        lblSlogan.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSlogan.setForeground(new Color(230, 210, 245));
        lblSlogan.setAlignmentX(Component.CENTER_ALIGNMENT);

        topoSidebar.add(logoCirculo);
        topoSidebar.add(Box.createVerticalStrut(12));
        topoSidebar.add(lblMarca);
        topoSidebar.add(Box.createVerticalStrut(10));
        topoSidebar.add(lblSlogan);

        sidebar.add(topoSidebar, BorderLayout.NORTH);

        JPanel baseSidebar = new JPanel(new BorderLayout());
        baseSidebar.setOpaque(false);
        btnVoltar.setPreferredSize(new Dimension(180, 38));
        baseSidebar.add(btnVoltar, BorderLayout.CENTER);
        sidebar.add(baseSidebar, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.WEST);

        // --- ÁREA PRINCIPAL ---
        JPanel areaCentral = new JPanel(new GridBagLayout());
        areaCentral.setBackground(COR_FUNDO);
        areaCentral.setBorder(new EmptyBorder(24, 32, 24, 32));

        JPanel cardFormulario = new JPanel(new BorderLayout(0, 14));
        cardFormulario.setBackground(Color.WHITE);
        cardFormulario.setBorder(new EmptyBorder(24, 32, 24, 32));
        cardFormulario.putClientProperty(FlatClientProperties.STYLE, "arc: 24;");

        // Cabeçalho do Card
        JPanel cabecalho = new JPanel();
        cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));
        cabecalho.setOpaque(false);

        JLabel titulo = new JLabel("Crie sua conta 💜");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(COR_TEXTO_TITULO);

        JLabel subtitulo = new JLabel("Faça parte da nossa comunidade!");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(COR_TEXTO_SEC);

        cabecalho.add(titulo);
        cabecalho.add(Box.createVerticalStrut(4));
        cabecalho.add(subtitulo);

        cardFormulario.add(cabecalho, BorderLayout.NORTH);

        // Corpo com 2 Colunas
        JPanel colunas = new JPanel(new GridLayout(1, 2, 28, 0));
        colunas.setOpaque(false);

        // COLUNA 1: Informações da conta
        JPanel colEsquerda = new JPanel(new GridBagLayout());
        colEsquerda.setOpaque(false);
        GridBagConstraints g1 = new GridBagConstraints();
        g1.fill = GridBagConstraints.HORIZONTAL;
        g1.weightx = 1;
        g1.gridx = 0;
        g1.gridy = 0;

        JLabel sec1 = new JLabel("Informações da conta");
        sec1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sec1.setForeground(COR_TEXTO_TITULO);
        g1.insets = new Insets(0, 0, 10, 0);
        colEsquerda.add(sec1, g1);

        g1.gridy++;
        g1.insets = new Insets(4, 0, 3, 0);
        colEsquerda.add(criarLabelCampo("Nome completo"), g1);
        g1.gridy++;
        g1.insets = new Insets(0, 0, 8, 0);
        colEsquerda.add(txtNome, g1);

        g1.gridy++;
        g1.insets = new Insets(4, 0, 3, 0);
        colEsquerda.add(criarLabelCampo("E-mail"), g1);
        g1.gridy++;
        g1.insets = new Insets(0, 0, 8, 0);
        colEsquerda.add(txtEmail, g1);

        g1.gridy++;
        g1.insets = new Insets(4, 0, 3, 0);
        colEsquerda.add(criarLabelCampo("Senha"), g1);
        g1.gridy++;
        g1.insets = new Insets(0, 0, 8, 0);
        colEsquerda.add(txtSenha, g1);

        g1.gridy++;
        g1.insets = new Insets(4, 0, 3, 0);
        colEsquerda.add(criarLabelCampo("Confirmar senha"), g1);
        g1.gridy++;
        g1.insets = new Insets(0, 0, 8, 0);
        colEsquerda.add(txtConfirmarSenha, g1);

        // COLUNA 2: Informações adicionais
        JPanel colDireita = new JPanel(new GridBagLayout());
        colDireita.setOpaque(false);
        GridBagConstraints g2 = new GridBagConstraints();
        g2.fill = GridBagConstraints.HORIZONTAL;
        g2.weightx = 1;
        g2.gridx = 0;
        g2.gridy = 0;

        JLabel sec2 = new JLabel("Informações adicionais");
        sec2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sec2.setForeground(COR_TEXTO_TITULO);
        g2.insets = new Insets(0, 0, 10, 0);
        colDireita.add(sec2, g2);

        g2.gridy++;
        g2.insets = new Insets(4, 0, 3, 0);
        colDireita.add(criarLabelCampo("Data de nascimento"), g2);
        g2.gridy++;
        g2.insets = new Insets(0, 0, 8, 0);
        colDireita.add(txtNascimento, g2);

        g2.gridy++;
        g2.insets = new Insets(4, 0, 3, 0);
        colDireita.add(criarLabelCampo("Cidade"), g2);
        g2.gridy++;
        g2.insets = new Insets(0, 0, 8, 0);
        colDireita.add(cbCidade, g2);

        g2.gridy++;
        g2.insets = new Insets(4, 0, 3, 0);
        colDireita.add(criarLabelCampo("Campus"), g2);
        g2.gridy++;
        g2.insets = new Insets(0, 0, 8, 0);
        colDireita.add(cbCampus, g2);

        g2.gridy++;
        g2.insets = new Insets(4, 0, 3, 0);
        colDireita.add(criarLabelCampo("Curso"), g2);
        g2.gridy++;
        g2.insets = new Insets(0, 0, 8, 0);
        colDireita.add(cbCurso, g2);

        colunas.add(colEsquerda);
        colunas.add(colDireita);
        cardFormulario.add(colunas, BorderLayout.CENTER);

        // Rodapé do Card
        JPanel rodape = new JPanel();
        rodape.setLayout(new BoxLayout(rodape, BoxLayout.Y_AXIS));
        rodape.setOpaque(false);
        rodape.setBorder(new EmptyBorder(4, 0, 0, 0));

        JPanel painelTipo = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        painelTipo.setOpaque(false);
        painelTipo.add(criarLabelCampo("Perfil:"));
        painelTipo.add(rbAluna);
        painelTipo.add(rbVoluntario);
        painelTipo.add(rbGestor);
        painelTipo.add(rbAdministrador);

        JPanel linhaInferiorRodape = new JPanel(new BorderLayout());
        linhaInferiorRodape.setOpaque(false);
        linhaInferiorRodape.add(chkTermos, BorderLayout.WEST);

        btnCadastrar.setPreferredSize(new Dimension(260, 42));
        linhaInferiorRodape.add(btnCadastrar, BorderLayout.EAST);

        rodape.add(painelTipo);
        rodape.add(Box.createVerticalStrut(10));
        rodape.add(linhaInferiorRodape);

        cardFormulario.add(rodape, BorderLayout.SOUTH);

        GridBagConstraints gbcMain = new GridBagConstraints();
        gbcMain.fill = GridBagConstraints.BOTH;
        gbcMain.weightx = 1;
        gbcMain.weighty = 1;
        areaCentral.add(cardFormulario, gbcMain);

        root.add(areaCentral, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void configurarEventos() {
        // Filtra os cursos automaticamente sempre que mudar o Campus
        cbCampus.addActionListener(e -> filtrarCursosPorCampus());

        btnVoltar.addActionListener(e -> {
            new LoginView().setVisible(true);
            dispose();
        });

        btnCadastrar.addActionListener(e -> {
            String nome = txtNome.getText().trim();
            String email = txtEmail.getText().trim();
            String nascimento = txtNascimento.getText().trim();

            String senha = new String(txtSenha.getPassword());
            String confirmar = new String(txtConfirmarSenha.getPassword());

            if (nome.isEmpty() ||
                    email.isEmpty() ||
                    nascimento.isEmpty() ||
                    senha.isEmpty() ||
                    confirmar.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Preencha os campos obrigatórios.");
                return;
            }

            if (!senha.equals(confirmar)) {
                JOptionPane.showMessageDialog(this,
                        "As senhas não coincidem.");
                return;
            }

            if (!chkTermos.isSelected()) {
                JOptionPane.showMessageDialog(this,
                        "Aceite os Termos de Uso e a Política de Privacidade para continuar.");
                return;
            }

            String tipo = "ALUNA";
            if (rbAdministrador.isSelected()) {
                tipo = "ADMINISTRADOR";
            } else if (rbGestor.isSelected()) {
                tipo = "GESTOR";
            } else if (rbVoluntario.isSelected()) {
                tipo = "VOLUNTARIO";
            }

            try {
                usuarioController.inserirUsuario(
                        nome,
                        email,
                        senha,
                        tipo,
                        nascimento,
                        (Cidade) cbCidade.getSelectedItem(),
                        (Curso) cbCurso.getSelectedItem()
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Cadastro realizado com sucesso!"
                );

                new LoginView().setVisible(true);
                dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage()
                );
            }
        });
    }

    private void carregarCidades() {
        cbCidade.removeAllItems();
        try {
            List<Cidade> cidades = cidadeController.listarCidades();
            if (cidades != null && !cidades.isEmpty()) {
                for (Cidade cidade : cidades) {
                    cbCidade.addItem(cidade);
                }
                return;
            }
        } catch (Exception ignored) {
            // Sem banco conectado: usa fallback local
        }

        Cidade maraba = new Cidade();
        maraba.setIdCidade(1);
        maraba.setNome("Marabá");
        cbCidade.addItem(maraba);
    }

    private void carregarCampi() {
        cbCampus.removeAllItems();
        todosCampi.clear();

        try {
            List<Campus> campi = campusController.listarCampi();
            if (campi != null && !campi.isEmpty()) {
                todosCampi.addAll(campi);
                for (Campus campus : todosCampi) {
                    cbCampus.addItem(campus);
                }
                return;
            }
        } catch (Exception ignored) {
            // Sem banco conectado: usa fallback local
        }

        String[] nomesCampi = {"Campus 1", "Campus 2", "Campus 3"};
        for (int i = 0; i < nomesCampi.length; i++) {
            Campus c = new Campus();
            c.setIdCampus(i + 1);
            c.setNome(nomesCampi[i]);
            todosCampi.add(c);
            cbCampus.addItem(c);
        }
    }

    private void carregarCursos() {
        todosCursos.clear();

        try {
            List<Curso> cursos = cursoController.listarCursos();
            if (cursos != null && !cursos.isEmpty()) {
                todosCursos.addAll(cursos);
                return;
            }
        } catch (Exception ignored) {
            // Sem banco conectado: usa fallback local
        }

        // Campus 1 (Folha 31) -> campus_id = 1
        adicionarCursosOffline(1, new String[]{
                "Artes Visuais",
                "Ciências Biológicas",
                "Ciências Sociais",
                "Física",
                "Geografia",
                "História",
                "Letras - Inglês",
                "Letras - Língua Portuguesa",
                "Matemática",
                "Pedagogia",
                "Química"
        });

        // Campus 2 (Folha 17) -> campus_id = 2
        adicionarCursosOffline(2, new String[]{
                "Engenharia Civil",
                "Engenharia da Computação",
                "Engenharia de Materiais",
                "Engenharia de Minas e Meio Ambiente",
                "Engenharia Elétrica",
                "Engenharia Mecânica",
                "Engenharia Química",
                "Geologia",
                "Sistemas de Informação"
        });

        // Campus 3 (Cidade Jardim) -> campus_id = 3
        adicionarCursosOffline(3, new String[]{
                "Administração",
                "Agronomia",
                "Ciências Contábeis",
                "Ciências Econômicas",
                "Direito",
                "Jornalismo",
                "Medicina Veterinária",
                "Psicologia",
                "Saúde Coletiva",
                "Serviço Social",
                "Zootecnia"
        });
    }

    private void adicionarCursosOffline(int campusId, String[] nomesCursos) {
        Campus campusObj = todosCampi.stream()
                .filter(c -> c.getIdCampus() == campusId)
                .findFirst()
                .orElse(null);

        for (String nomeCurso : nomesCursos) {
            Curso curso = new Curso();
            curso.setIdCurso(todosCursos.size() + 1);
            curso.setNome(nomeCurso);
            curso.setCampus(campusObj); // Se no seu model Curso o campo for int, troque por: curso.setCampusId(campusId);
            todosCursos.add(curso);
        }
    }

    private void filtrarCursosPorCampus() {
        cbCurso.removeAllItems();
        Campus campusSelecionado = (Campus) cbCampus.getSelectedItem();

        if (campusSelecionado == null) {
            return;
        }

        for (Curso curso : todosCursos) {
            // Verifica se o curso pertence ao campus selecionado (por ID ou objeto Campus)
            boolean mesmoCampus = curso.getCampus() != null
                    && curso.getCampus().getIdCampus() == campusSelecionado.getIdCampus();

            // Se no seu model Curso você usar int campusId em vez de objeto Campus, use:
            // boolean mesmoCampus = curso.getCampusId() == campusSelecionado.getIdCampus();

            if (mesmoCampus) {
                cbCurso.addItem(curso);
            }
        }
    }

    public static void main(String[] args) {
        try {
            FlatLightLaf.setup();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new CadastroView().setVisible(true));
    }
}