package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import controller.PerfilController;
import controller.UsuarioController;
import model.Perfil;
import model.Usuario;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;

public class PainelEditarPerfil extends JPanel {

    private static final Color COR_FUNDO = new Color(248, 243, 252);
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);
    private static final Color COR_TEXTO_TITULO = new Color(59, 13, 96);
    private static final Color COR_TEXTO_SEC = new Color(115, 95, 135);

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

        JLabel titulo = new JLabel("⚙ Editar perfil");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(COR_TEXTO_TITULO);
        card.add(titulo, BorderLayout.NORTH);

        // Corpo: Esquerda (Foto) | Direita (Campos)
        JPanel corpo = new JPanel(new BorderLayout(32, 0));
        corpo.setOpaque(false);

        JPanel painelFoto = new JPanel();
        painelFoto.setLayout(new BoxLayout(painelFoto, BoxLayout.Y_AXIS));
        painelFoto.setOpaque(false);
        painelFoto.setBorder(new EmptyBorder(10, 10, 0, 10));

        lblFoto = new AvatarCircular(120);
        lblFoto.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnAlterarFoto = new JButton("Alterar foto");
        btnAlterarFoto.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAlterarFoto.setBackground(new Color(243, 232, 255));
        btnAlterarFoto.setForeground(COR_PRIMARIA);
        btnAlterarFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnAlterarFoto.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAlterarFoto.putClientProperty(FlatClientProperties.STYLE, "arc: 16; borderWidth: 0; focusWidth: 0; margin: 6,16,6,16;");
        btnAlterarFoto.addActionListener(e -> escolherFoto());

        painelFoto.add(lblFoto);
        painelFoto.add(Box.createVerticalStrut(12));
        painelFoto.add(btnAlterarFoto);

        // Campos
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtNomeCompleto = criarCampo("Seu nome completo");
        txtNomeUsuario = criarCampo("@seu_usuario");
        txtEmail = criarCampo("seu.email@unifesspa.edu.br");
        txtTelefone = criarCampo("(94) 99999-9999");

        adicionarCampo(form, gbc, "Nome completo", txtNomeCompleto);
        adicionarCampo(form, gbc, "Nome de usuário", txtNomeUsuario);

        // Linha dupla: Email + Telefone
        JPanel linhaContato = new JPanel(new GridLayout(1, 2, 14, 0));
        linhaContato.setOpaque(false);

        JPanel pEmail = new JPanel(new BorderLayout(0, 4));
        pEmail.setOpaque(false);
        pEmail.add(criarLabel("E-mail"), BorderLayout.NORTH);
        pEmail.add(txtEmail, BorderLayout.CENTER);

        JPanel pTel = new JPanel(new BorderLayout(0, 4));
        pTel.setOpaque(false);
        pTel.add(criarLabel("Telefone"), BorderLayout.NORTH);
        pTel.add(txtTelefone, BorderLayout.CENTER);

        linhaContato.add(pEmail);
        linhaContato.add(pTel);
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(linhaContato, gbc);
        gbc.gridy++;

        // Biografia
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(criarLabel("Biografia"), gbc);
        gbc.gridy++;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        txtBio = new JTextArea(3, 30);
        txtBio.setLineWrap(true);
        txtBio.setWrapStyleWord(true);
        txtBio.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBio.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Conte um pouco sobre você...");
        JScrollPane scrollBio = new JScrollPane(txtBio);
        scrollBio.setBorder(BorderFactory.createLineBorder(new Color(226, 212, 240)));
        form.add(scrollBio, gbc);

        corpo.add(painelFoto, BorderLayout.WEST);
        corpo.add(form, BorderLayout.CENTER);
        card.add(corpo, BorderLayout.CENTER);

        // Rodapé: Excluir conta (Esquerda) | Cancelar + Salvar alterações (Direita)
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);

        JButton btnExcluir = new JButton("🗑 Excluir conta");
        btnExcluir.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnExcluir.setForeground(new Color(220, 38, 38));
        btnExcluir.setContentAreaFilled(false);
        btnExcluir.setBorderPainted(false);
        btnExcluir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExcluir.addActionListener(e -> {
            if (usuario != null) {
                usuarioController.deletarUsuario(usuario.getIdPessoa());
                homeView.dispose();
                new LoginView().setVisible(true);
            }
        });

        JPanel botoesDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoesDireita.setOpaque(false);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCancelar.setBackground(new Color(240, 235, 248));
        btnCancelar.setForeground(COR_TEXTO_TITULO);
        btnCancelar.setPreferredSize(new Dimension(115, 40));
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancelar.putClientProperty(FlatClientProperties.STYLE, "arc: 18; borderWidth: 0; focusWidth: 0;");
        btnCancelar.addActionListener(e -> homeView.abrirPerfil());

        JButton btnSalvar = new JButton("Salvar alterações");
        btnSalvar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSalvar.setBackground(COR_PRIMARIA);
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setPreferredSize(new Dimension(160, 40));
        btnSalvar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSalvar.putClientProperty(FlatClientProperties.STYLE, "arc: 18; borderWidth: 0; focusWidth: 0;");
        btnSalvar.addActionListener(e -> salvarAlteracoes());

        botoesDireita.add(btnCancelar);
        botoesDireita.add(btnSalvar);

        rodape.add(btnExcluir, BorderLayout.WEST);
        rodape.add(botoesDireita, BorderLayout.EAST);
        card.add(rodape, BorderLayout.SOUTH);

        GridBagConstraints gbcMain = new GridBagConstraints();
        gbcMain.fill = GridBagConstraints.BOTH;
        gbcMain.weightx = 1;
        gbcMain.weighty = 1;
        add(card, gbcMain);
    }

    private void adicionarCampo(JPanel form, GridBagConstraints gbc, String label, JTextField campo) {
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(criarLabel(label), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(campo, gbc);
        gbc.gridy++;
    }

    private JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(COR_TEXTO_TITULO);
        return lbl;
    }

    private JTextField criarCampo(String placeholder) {
        JTextField campo = new JTextField();
        campo.setPreferredSize(new Dimension(0, 38));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        campo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; margin: 0,10,0,10;");
        return campo;
    }

    private void carregarDadosAtuais() {
        if (usuario != null) {
            txtNomeCompleto.setText(usuario.getNome());
            txtEmail.setText(usuario.getEmail());
            txtNomeUsuario.setText("@" + usuario.getNome().toLowerCase().replace(" ", "_"));
        }
        txtBio.setText("Sonhe, estude, ore e confie. 💜");

        try {
            if (usuario != null && usuario.getIdPessoa() > 0) {
                Perfil perfil = perfilController.carregarPerfil(usuario.getIdPessoa());
                if (perfil != null) {
                    if (perfil.getNomePerfil() != null) txtNomeUsuario.setText(perfil.getNomePerfil());
                    if (perfil.getTelefone() != null) txtTelefone.setText(perfil.getTelefone());
                    if (perfil.getBio() != null) txtBio.setText(perfil.getBio());
                    if (perfil.getFotoCaminho() != null && !perfil.getFotoCaminho().isEmpty()) {
                        caminhoFotoAtual = perfil.getFotoCaminho();
                        File f = new File(caminhoFotoAtual);
                        if (f.exists()) lblFoto.setImagem(ImageIO.read(f));
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void salvarAlteracoes() {
        if (usuario != null) {
            usuario.setNome(txtNomeCompleto.getText().trim());
            usuario.setEmail(txtEmail.getText().trim());
        }

        try {
            if (usuario != null && usuario.getIdPessoa() > 0) {
                perfilController.salvarPerfil(
                        usuario.getIdPessoa(),
                        txtNomeUsuario.getText().trim(),
                        txtBio.getText().trim(),
                        caminhoFotoAtual,
                        txtTelefone.getText().trim()
                );
            }
        } catch (Exception ignored) {
        }

        JOptionPane.showMessageDialog(this, "Alterações salvas com sucesso! 💜");
        homeView.abrirPerfil();
    }

    private void escolherFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Selecione uma foto de perfil");
        chooser.setFileFilter(new FileNameExtensionFilter("Imagens (JPG, PNG)", "jpg", "jpeg", "png"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File arquivo = chooser.getSelectedFile();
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
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42));
                FontMetrics fm = g2.getFontMetrics();
                String ico = "👤";
                g2.drawString(ico, (tamanho - fm.stringWidth(ico)) / 2, (tamanho + fm.getAscent()) / 2 - 4);
            }
            g2.dispose();
        }
    }
}