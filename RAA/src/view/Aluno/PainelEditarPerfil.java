package view.Aluno;

import controller.PerfilController;
import controller.UsuarioController;
import model.Perfil;
import model.Usuario;
import view.Componentes.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;

public class PainelEditarPerfil extends JPanel {
    private final Usuario usuario;
    private final HomeView homeView;
    private final PerfilController perfilController = new PerfilController();
    private final UsuarioController usuarioController = new UsuarioController();

    private AvatarCircular lblFoto;
    private JTextField txtNomeCompleto;
    private JTextField txtNomeUsuario;
    private JTextField txtEmail;
    private JTextField txtTelefone;
    private JTextArea txtBio;
    private String caminhoFotoAtual = "";

    public PainelEditarPerfil(Usuario usuario, HomeView homeView) {
        this.usuario = usuario;
        this.homeView = homeView;

        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO_APP);

        montarPagina();
        carregarDadosAtuais();
    }

    private void montarPagina() {
        Pilha pagina = new Pilha(0);
        pagina.adicionar(LogoRedeLilas.criarBannerHorizontal(
                "Editar perfil",
                "Atualize sua foto, nome de exibição, telefone e biografia.",
                Icones.usuario(24, Color.WHITE)
        ), 10);

        CartaoArredondado card = new CartaoArredondado(Tema.BRANCO, null, 22, true);
        card.setPreenchimento(22, 26);
        card.setLayout(new BorderLayout(28, 16));

        JPanel colFoto = new JPanel();
        colFoto.setLayout(new BoxLayout(colFoto, BoxLayout.Y_AXIS));
        colFoto.setOpaque(false);

        lblFoto = new AvatarCircular(116);
        lblFoto.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnAlterarFoto = Botoes.contorno("Escolher foto", Tema.PRIMARIA_ESCURA, Icones.imagem(16, Tema.PRIMARIA_ESCURA));
        btnAlterarFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnAlterarFoto.addActionListener(e -> escolherFoto());

        colFoto.add(lblFoto);
        colFoto.add(Box.createVerticalStrut(12));
        colFoto.add(btnAlterarFoto);

        txtNomeCompleto = criarCampo("Seu nome completo");
        txtNomeUsuario = criarCampo("@seu_usuario");
        txtEmail = criarCampo("seu.email@unifesspa.edu.br");
        txtTelefone = criarCampo("(94) 99999-9999");

        JPanel linhaContato = new JPanel(new GridLayout(1, 2, 14, 0));
        linhaContato.setOpaque(false);
        linhaContato.add(new Pilha(0).adicionar(rotulo("E-mail"), 4).adicionar(txtEmail, 0));
        linhaContato.add(new Pilha(0).adicionar(rotulo("Telefone"), 4).adicionar(txtTelefone, 0));

        txtBio = new JTextArea(3, 20);
        txtBio.setLineWrap(true);
        txtBio.setWrapStyleWord(true);
        txtBio.setMargin(new Insets(8, 12, 8, 12));
        txtBio.setFont(Tema.fonte(Font.PLAIN, 14));
        txtBio.putClientProperty("JTextArea.placeholderText", "Conte um pouco sobre você...");
        JScrollPane scrollBio = new JScrollPane(txtBio);
        scrollBio.setBorder(BorderFactory.createLineBorder(Tema.BORDA));

        Pilha campos = new Pilha(6);
        campos.adicionar(rotulo("Nome completo"), 4);
        campos.adicionar(txtNomeCompleto, 12);
        campos.adicionar(rotulo("Nome de usuário"), 4);
        campos.adicionar(txtNomeUsuario, 12);
        campos.adicionar(linhaContato, 12);
        campos.adicionar(rotulo("Biografia"), 4);
        campos.adicionar(scrollBio, 0);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);

        JButton btnExcluir = Botoes.contorno("Excluir conta", Tema.REPROVADO);
        btnExcluir.addActionListener(e -> {
            if (usuario != null) {
                usuarioController.deletarUsuario(usuario.getIdPessoa());
                homeView.dispose();
                new LoginView().setVisible(true);
            }
        });

        JPanel botoesDir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoesDir.setOpaque(false);

        JButton btnCancelar = Botoes.contorno("Cancelar", Tema.PRIMARIA_ESCURA);
        btnCancelar.addActionListener(e -> homeView.abrirPerfil());

        JButton btnSalvar = Botoes.primario("Salvar alterações", Icones.check(16, Tema.BRANCO));
        btnSalvar.addActionListener(e -> salvarAlteracoes());

        botoesDir.add(btnCancelar);
        botoesDir.add(btnSalvar);

        rodape.add(btnExcluir, BorderLayout.WEST);
        rodape.add(botoesDir, BorderLayout.EAST);

        card.add(colFoto, BorderLayout.WEST);
        card.add(campos, BorderLayout.CENTER);
        card.add(rodape, BorderLayout.SOUTH);

        pagina.adicionar(card, 0);

        PainelRolavel corpo = new PainelRolavel(new BorderLayout());
        corpo.setOpaque(false);
        corpo.setBorder(new EmptyBorder(22, 28, 16, 20));
        corpo.add(pagina, BorderLayout.NORTH);

        JScrollPane rolagem = new JScrollPane(corpo);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(28);

        add(rolagem, BorderLayout.CENTER);
    }

    private JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fonte(Font.BOLD, 14));
        l.setForeground(Tema.PRIMARIA_ESCURA);
        return l;
    }

    private JTextField criarCampo(String placeholder) {
        JTextField campo = new JTextField();
        campo.putClientProperty("JTextField.placeholderText", placeholder);
        campo.setMargin(new Insets(8, 12, 8, 12));
        return campo;
    }

    private void carregarDadosAtuais() {
        txtBio.setText("");
        if (usuario != null) {
            txtNomeCompleto.setText(usuario.getNome());
            txtEmail.setText(usuario.getEmail());
            txtNomeUsuario.setText("@" + usuario.getNome().toLowerCase().replace(" ", "_"));
        }

        try {
            if (usuario != null && usuario.getIdPessoa() > 0) {
                Perfil perfil = perfilController.carregarPerfil(usuario.getIdPessoa());
                if (perfil != null) {
                    if (perfil.getNomePerfil() != null && !perfil.getNomePerfil().isBlank()) {
                        txtNomeUsuario.setText(perfil.getNomePerfil());
                    }
                    if (perfil.getTelefone() != null) {
                        txtTelefone.setText(perfil.getTelefone());
                    }
                    if (perfil.getBio() != null) {
                        txtBio.setText(perfil.getBio());
                    }
                    if (perfil.getFotoCaminho() != null && !perfil.getFotoCaminho().isBlank()) {
                        caminhoFotoAtual = perfil.getFotoCaminho();
                        File f = new File(caminhoFotoAtual);
                        if (f.exists()) {
                            lblFoto.setImagem(ImageIO.read(f));
                        }
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar perfil: " + e.getMessage());
        }
    }

    private void salvarAlteracoes() {
        if (usuario == null || usuario.getIdPessoa() <= 0) {
            JOptionPane.showMessageDialog(this, "Usuário inválido.");
            return;
        }

        try {
            usuario.setNome(txtNomeCompleto.getText().trim());
            usuario.setEmail(txtEmail.getText().trim());

            perfilController.salvarPerfil(
                    usuario.getIdPessoa(),
                    txtNomeUsuario.getText().trim(),
                    txtBio.getText().trim(),
                    caminhoFotoAtual,
                    txtTelefone.getText().trim()
            );

            JOptionPane.showMessageDialog(this, "Alterações salvas com sucesso!");
            homeView.abrirPerfil();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erro ao salvar perfil no banco: " + e.getMessage());
        }
    }

    private void escolherFoto() {
        File arquivo = EscolherImagem.escolher(this);
        if (arquivo != null) {
            caminhoFotoAtual = arquivo.getAbsolutePath();
            try {
                lblFoto.setImagem(ImageIO.read(arquivo));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private static class AvatarCircular extends JComponent {
        private BufferedImage imagem;
        private final int tamanho;

        public AvatarCircular(int tamanho) {
            this.tamanho = tamanho;
            setPreferredSize(new Dimension(tamanho, tamanho));
            setMaximumSize(new Dimension(tamanho, tamanho));
        }

        public void setImagem(BufferedImage imagem) {
            this.imagem = imagem;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Ellipse2D.Double circulo = new Ellipse2D.Double(2, 2, tamanho - 4, tamanho - 4);
            if (imagem != null) {
                g2.setClip(circulo);
                g2.drawImage(imagem, 2, 2, tamanho - 4, tamanho - 4, null);
                g2.setClip(null);
            } else {
                g2.setColor(new Color(196, 165, 235));
                g2.fill(circulo);
                g2.setColor(Color.WHITE);
                int headD = tamanho / 3;
                g2.fillOval((tamanho - headD) / 2, tamanho / 4, headD, headD);
                int bodyW = (int) (tamanho * 0.56);
                int bodyH = (int) (tamanho * 0.36);
                g2.fillArc((tamanho - bodyW) / 2, (int) (tamanho * 0.60), bodyW, bodyH, 0, 180);
            }
            g2.dispose();
        }
    }
}
