package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import controller.PerfilController;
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

public class PainelPerfil extends JPanel {

    private final Usuario usuario;
    private final PerfilController perfilController;

    private AvatarCircular lblFoto;
    private JTextField txtNomePerfil;
    private JTextField txtTelefone;
    private JTextArea txtBio;
    private JButton btnSalvar;
    private String caminhoFotoAtual = "";

    public PainelPerfil(Usuario usuario) {
        this.usuario = usuario;
        this.perfilController = new PerfilController();

        setLayout(new BorderLayout());
        setBackground(new Color(75, 40, 130));

        montarTela();
        carregarDadosEmSegundoPlano();
    }

    private void montarTela() {
        JLabel titulo = new JLabel("Meu Perfil", SwingConstants.CENTER);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        titulo.setBorder(new EmptyBorder(20, 0, 10, 0));
        add(titulo, BorderLayout.NORTH);

        JPanel painelCentral = new JPanel();
        painelCentral.setOpaque(false);
        painelCentral.setLayout(new BoxLayout(painelCentral, BoxLayout.Y_AXIS));
        painelCentral.setBorder(new EmptyBorder(15, 60, 30, 60));

        // --- Avatar Circular com Graphics2D ---
        lblFoto = new AvatarCircular(110);
        lblFoto.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnEscolherFoto = new JButton("Alterar Foto");
        btnEscolherFoto.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        btnEscolherFoto.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEscolherFoto.addActionListener(e -> escolherFoto());

        painelCentral.add(lblFoto);
        painelCentral.add(Box.createVerticalStrut(10));
        painelCentral.add(btnEscolherFoto);
        painelCentral.add(Box.createVerticalStrut(20));

        // --- Informações Fixas ---
        painelCentral.add(criarLabel("Nome: " + usuario.getNome(), Font.BOLD, 18));
        painelCentral.add(Box.createVerticalStrut(6));
        painelCentral.add(criarLabel("E-mail: " + usuario.getEmail(), Font.PLAIN, 16));
        painelCentral.add(Box.createVerticalStrut(6));
        painelCentral.add(criarLabel("Perfil de acesso: " + usuario.getTipo(), Font.PLAIN, 16));
        painelCentral.add(Box.createVerticalStrut(20));

        // --- Campos Editáveis com Placeholders do FlatLaf ---
        painelCentral.add(criarLabel("Nome de Perfil (@):", Font.BOLD, 15));
        painelCentral.add(Box.createVerticalStrut(5));
        txtNomePerfil = criarCampoTexto("Ex: @maria.silva");
        painelCentral.add(txtNomePerfil);
        painelCentral.add(Box.createVerticalStrut(15));

        painelCentral.add(criarLabel("Telefone:", Font.BOLD, 15));
        painelCentral.add(Box.createVerticalStrut(5));
        txtTelefone = criarCampoTexto("Ex: (94) 99999-9999");
        painelCentral.add(txtTelefone);
        painelCentral.add(Box.createVerticalStrut(15));

        painelCentral.add(criarLabel("Bio:", Font.BOLD, 15));
        painelCentral.add(Box.createVerticalStrut(5));
        txtBio = new JTextArea(4, 30);
        txtBio.setFont(new Font("SansSerif", Font.PLAIN, 15));
        txtBio.setLineWrap(true);
        txtBio.setWrapStyleWord(true);
        txtBio.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Conte um pouco sobre você...");

        JScrollPane scrollBio = new JScrollPane(txtBio);
        scrollBio.setMaximumSize(new Dimension(500, 100));
        scrollBio.setAlignmentX(Component.LEFT_ALIGNMENT);
        painelCentral.add(scrollBio);
        painelCentral.add(Box.createVerticalStrut(25));

        // --- Botão Salvar em Pílula ---
        btnSalvar = new JButton("Salvar Alterações");
        btnSalvar.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnSalvar.setBackground(new Color(46, 204, 113));
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSalvar.setPreferredSize(new Dimension(200, 40));
        btnSalvar.setMaximumSize(new Dimension(200, 40));
        btnSalvar.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        btnSalvar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSalvar.addActionListener(e -> salvarEmSegundoPlano());

        painelCentral.add(btnSalvar);

        JScrollPane scrollGeral = new JScrollPane(painelCentral);
        scrollGeral.setOpaque(false);
        scrollGeral.getViewport().setOpaque(false);
        scrollGeral.setBorder(null);
        add(scrollGeral, BorderLayout.CENTER);
    }

    // SwingWorker: busca dados no banco sem travar a interface
    private void carregarDadosEmSegundoPlano() {
        new SwingWorker<Perfil, Void>() {
            @Override
            protected Perfil doInBackground() {
                return perfilController.carregarPerfil(usuario.getId()); // Ajuste para getIdPessoa() se necessário
            }

            @Override
            protected void done() {
                try {
                    Perfil perfil = get();
                    if (perfil != null) {
                        txtNomePerfil.setText(perfil.getNomePerfil());
                        txtTelefone.setText(perfil.getTelefone() != null ? perfil.getTelefone() : "");
                        txtBio.setText(perfil.getBio() != null ? perfil.getBio() : "");

                        if (perfil.getFotoCaminho() != null && !perfil.getFotoCaminho().isEmpty()) {
                            caminhoFotoAtual = perfil.getFotoCaminho();
                            carregarImagemComImageIO(caminhoFotoAtual);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    // SwingWorker: salva no banco em segundo plano
    private void salvarEmSegundoPlano() {
        btnSalvar.setEnabled(false);
        btnSalvar.setText("Salvando...");

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return perfilController.salvarPerfil(
                        usuario.getId(), // Ajuste para getIdPessoa() se necessário
                        txtNomePerfil.getText(),
                        txtBio.getText(),
                        caminhoFotoAtual,
                        txtTelefone.getText()
                );
            }

            @Override
            protected void done() {
                try {
                    String mensagem = get();
                    JOptionPane.showMessageDialog(PainelPerfil.this, mensagem, "Perfil", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(PainelPerfil.this, "Erro inesperado ao salvar.", "Erro", JOptionPane.ERROR_MESSAGE);
                } finally {
                    btnSalvar.setEnabled(true);
                    btnSalvar.setText("Salvar Alterações");
                }
            }
        }.execute();
    }

    private void escolherFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Selecione uma foto de perfil");
        chooser.setFileFilter(new FileNameExtensionFilter("Imagens (JPG, PNG)", "jpg", "jpeg", "png"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File arquivo = chooser.getSelectedFile();
            caminhoFotoAtual = arquivo.getAbsolutePath();
            carregarImagemComImageIO(caminhoFotoAtual);
        }
    }

    private void carregarImagemComImageIO(String caminho) {
        try {
            File arquivo = new File(caminho);
            if (arquivo.exists()) {
                BufferedImage img = ImageIO.read(arquivo);
                lblFoto.setImagem(img);
            }
        } catch (Exception e) {
            System.err.println("Erro ao ler imagem: " + e.getMessage());
        }
    }

    private JLabel criarLabel(String texto, int estilo, int tamanho) {
        JLabel label = new JLabel(texto);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", estilo, tamanho));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField criarCampoTexto(String placeholder) {
        JTextField campo = new JTextField();
        campo.setFont(new Font("SansSerif", Font.PLAIN, 15));
        campo.setMaximumSize(new Dimension(500, 38));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        return campo;
    }

    // Componente customizado com Graphics2D para foto redonda suave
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
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            Ellipse2D.Double circulo = new Ellipse2D.Double(2, 2, tamanho - 4, tamanho - 4);

            if (imagem != null) {
                g2.setClip(circulo);
                g2.drawImage(imagem, 2, 2, tamanho - 4, tamanho - 4, null);
                g2.setClip(null);
            } else {
                g2.setColor(new Color(105, 65, 165));
                g2.fill(circulo);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                String txt = "Sem Foto";
                g2.drawString(txt, (tamanho - fm.stringWidth(txt)) / 2, (tamanho + fm.getAscent()) / 2 - 2);
            }

            // Borda branca circular
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(circulo);
            g2.dispose();
        }
    }
}