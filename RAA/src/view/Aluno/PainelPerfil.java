package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import controller.PerfilController;
import controller.RelatoController;
import model.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PainelPerfil extends JPanel {

    private static final Color COR_FUNDO = new Color(248, 243, 252);
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);
    private static final Color COR_TEXTO_TITULO = new Color(59, 13, 96);
    private static final Color COR_TEXTO_SEC = new Color(115, 95, 135);

    private final Usuario usuario;
    private final HomeView homeView;
    private final PerfilController perfilController = new PerfilController();
    private final RelatoController relatoController = new RelatoController();

    private AvatarCircular lblFoto;
    private JLabel lblNome;
    private JLabel lblArroba;
    private JLabel lblBio;
    private JLabel lblQtdRelatos;
    private JPanel listaMeusRelatosPanel;

    public PainelPerfil(Usuario usuario, HomeView homeView) {
        this.usuario = usuario;
        this.homeView = homeView;

        setLayout(new BorderLayout(0, 16));
        setBackground(COR_FUNDO);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        montarTopoPerfil();
        montarMeusRelatos();
        carregarDados();
    }

    private void montarTopoPerfil() {
        JPanel blocoSuperior = new JPanel();
        blocoSuperior.setLayout(new BoxLayout(blocoSuperior, BoxLayout.Y_AXIS));
        blocoSuperior.setOpaque(false);

        // Card de Cabeçalho do Perfil
        JPanel cardHeader = new JPanel(new BorderLayout(20, 0));
        cardHeader.setBackground(Color.WHITE);
        cardHeader.setBorder(new EmptyBorder(22, 26, 22, 26));
        cardHeader.putClientProperty(FlatClientProperties.STYLE, "arc: 22;");

        lblFoto = new AvatarCircular(92);

        JPanel infoUsuario = new JPanel();
        infoUsuario.setLayout(new BoxLayout(infoUsuario, BoxLayout.Y_AXIS));
        infoUsuario.setOpaque(false);

        String nomeInicial = (usuario != null && usuario.getNome() != null) ? usuario.getNome() : "Usuária Rede Lilás";
        lblNome = new JLabel(nomeInicial);
        lblNome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblNome.setForeground(COR_TEXTO_TITULO);

        lblArroba = new JLabel("@" + nomeInicial.toLowerCase().replace(" ", "_"));
        lblArroba.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblArroba.setForeground(COR_TEXTO_SEC);

        lblBio = new JLabel("Sonhe, estude, ore e confie. 💜");
        lblBio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblBio.setForeground(new Color(65, 55, 80));

        infoUsuario.add(lblNome);
        infoUsuario.add(Box.createVerticalStrut(2));
        infoUsuario.add(lblArroba);
        infoUsuario.add(Box.createVerticalStrut(10));
        infoUsuario.add(lblBio);

        JPanel direitaBotao = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        direitaBotao.setOpaque(false);
        JButton btnEditar = new JButton("Editar perfil");
        btnEditar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEditar.setBackground(COR_PRIMARIA);
        btnEditar.setForeground(Color.WHITE);
        btnEditar.setPreferredSize(new Dimension(130, 38));
        btnEditar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEditar.putClientProperty(FlatClientProperties.STYLE, "arc: 18; borderWidth: 0; focusWidth: 0;");
        btnEditar.addActionListener(e -> homeView.abrirEditarPerfil());
        direitaBotao.add(btnEditar);

        cardHeader.add(lblFoto, BorderLayout.WEST);
        cardHeader.add(infoUsuario, BorderLayout.CENTER);
        cardHeader.add(direitaBotao, BorderLayout.EAST);

        // 3 Cards de Métricas (Relatos, Comentários, Curtidas)
        JPanel gridMetricas = new JPanel(new GridLayout(1, 3, 16, 0));
        gridMetricas.setOpaque(false);
        gridMetricas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));

        lblQtdRelatos = new JLabel("0");
        gridMetricas.add(criarCardMetrica("💬", lblQtdRelatos, "Relatos"));
        gridMetricas.add(criarCardMetrica("💭", new JLabel("18"), "Comentários"));
        gridMetricas.add(criarCardMetrica("💜", new JLabel("64"), "Apoios"));

        blocoSuperior.add(cardHeader);
        blocoSuperior.add(Box.createVerticalStrut(14));
        blocoSuperior.add(gridMetricas);

        add(blocoSuperior, BorderLayout.NORTH);
    }

    private JPanel criarCardMetrica(String icone, JLabel lblValor, String titulo) {
        JPanel card = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 16));
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 18;");

        JLabel lblIcone = new JLabel(icone);
        lblIcone.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblValor.setForeground(COR_TEXTO_TITULO);

        JLabel lblSub = new JLabel(titulo);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(COR_TEXTO_SEC);

        textos.add(lblValor);
        textos.add(lblSub);

        card.add(lblIcone);
        card.add(textos);
        return card;
    }

    private void montarMeusRelatos() {
        JPanel secaoRelatos = new JPanel(new BorderLayout(0, 10));
        secaoRelatos.setOpaque(false);

        JLabel lblSecao = new JLabel("Meus relatos");
        lblSecao.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblSecao.setForeground(COR_TEXTO_TITULO);
        secaoRelatos.add(lblSecao, BorderLayout.NORTH);

        listaMeusRelatosPanel = new JPanel();
        listaMeusRelatosPanel.setLayout(new BoxLayout(listaMeusRelatosPanel, BoxLayout.Y_AXIS));
        listaMeusRelatosPanel.setBackground(COR_FUNDO);

        JScrollPane scroll = new JScrollPane(listaMeusRelatosPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        secaoRelatos.add(scroll, BorderLayout.CENTER);
        add(secaoRelatos, BorderLayout.CENTER);
    }

    private void carregarDados() {
        // 1. Tenta carregar dados do perfil do banco
        try {
            if (usuario != null && usuario.getIdPessoa() > 0) {
                Perfil perfil = perfilController.carregarPerfil(usuario.getIdPessoa());
                if (perfil != null) {
                    if (perfil.getNomePerfil() != null && !perfil.getNomePerfil().isEmpty()) {
                        lblArroba.setText(perfil.getNomePerfil().startsWith("@")
                                ? perfil.getNomePerfil()
                                : "@" + perfil.getNomePerfil());
                    }
                    if (perfil.getBio() != null && !perfil.getBio().isEmpty()) {
                        lblBio.setText(perfil.getBio());
                    }
                    if (perfil.getFotoCaminho() != null && !perfil.getFotoCaminho().isEmpty()) {
                        File arq = new File(perfil.getFotoCaminho());
                        if (arq.exists()) {
                            lblFoto.setImagem(ImageIO.read(arq));
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }

        // 2. Carrega relatos da aluna (banco ou memória)
        List<Relato> meus = new ArrayList<>();
        try {
            if (usuario != null && usuario.getIdPessoa() > 0) {
                List<Relato> doBanco = relatoController.listarRelatosDoAluno(usuario.getIdPessoa());
                if (doBanco != null) meus.addAll(doBanco);
            }
        } catch (Exception ignored) {
        }

        if (meus.isEmpty()) {
            meus.addAll(GerenciadorRelatos.relatos);
        }

        lblQtdRelatos.setText(String.valueOf(meus.size()));
        listaMeusRelatosPanel.removeAll();

        if (meus.isEmpty()) {
            JLabel vazio = new JLabel("Você ainda não publicou nenhum relato.");
            vazio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            vazio.setForeground(COR_TEXTO_SEC);
            listaMeusRelatosPanel.add(vazio);
        } else {
            for (Relato r : meus) {
                listaMeusRelatosPanel.add(criarMiniCardRelato(r));
                listaMeusRelatosPanel.add(Box.createVerticalStrut(10));
            }
        }

        listaMeusRelatosPanel.revalidate();
        listaMeusRelatosPanel.repaint();
    }

    private JPanel criarMiniCardRelato(Relato r) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 16;");

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);

        JLabel tagCat = new JLabel(r.getCategoria() != null ? r.getCategoria().name().replace("_", " ") : "RELATO");
        tagCat.setFont(new Font("Segoe UI", Font.BOLD, 11));
        tagCat.setForeground(COR_PRIMARIA);

        JLabel lblStatus = new JLabel("Status: " + (r.getStatus() != null ? r.getStatus().name() : "PENDENTE"));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblStatus.setForeground(r.getStatus() == StatusRelato.APROVADO ? new Color(22, 163, 74) : new Color(217, 119, 6));

        topo.add(tagCat, BorderLayout.WEST);
        topo.add(lblStatus, BorderLayout.EAST);

        JLabel lblDesc = new JLabel("<html>" + r.getDescricao() + "</html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(new Color(55, 45, 70));

        card.add(topo, BorderLayout.NORTH);
        card.add(lblDesc, BorderLayout.CENTER);
        return card;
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
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
                FontMetrics fm = g2.getFontMetrics();
                String ico = "👤";
                g2.drawString(ico, (tamanho - fm.stringWidth(ico)) / 2, (tamanho + fm.getAscent()) / 2 - 4);
            }
            g2.dispose();
        }
    }
}