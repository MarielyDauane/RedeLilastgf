package view.Aluno;

import controller.ComunicadoController;
import controller.PerfilController;
import controller.RelatoController;
import model.Comunicado;
import model.Perfil;
import model.Relato;
import model.StatusRelato;
import model.Usuario;
import view.Componentes.*;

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

    private final Usuario usuario;
    private final HomeView homeView;
    private final PerfilController perfilController = new PerfilController();
    private final RelatoController relatoController = new RelatoController();
    private final ComunicadoController comunicadoController = new ComunicadoController();
    // Gestor institucional não tem relatos: o perfil dele mostra os comunicados
    private final boolean ehGestor;

    private AvatarCircular lblFoto;
    private JLabel lblNome;
    private JLabel lblArroba;
    private TextoQuebrado lblBio;
    private JLabel lblQtdRelatos;
    private JLabel lblQtdAprovados;
    private JLabel lblQtdPendentes;
    private final ListaVertical listaMeusRelatos = new ListaVertical();

    public PainelPerfil(Usuario usuario, HomeView homeView) {
        this.usuario = usuario;
        this.homeView = homeView;
        this.ehGestor = homeView != null && homeView.ehGestor();

        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO_APP);

        montarPagina();
        carregarDados();
    }

    private void montarPagina() {
        Pilha pagina = new Pilha(0);
        pagina.adicionar(LogoRedeLilas.criarBannerHorizontal(
                "Meu perfil",
                ehGestor
                        ? "Gerencie suas informações pessoais e acompanhe o status dos seus comunicados."
                        : "Gerencie suas informações pessoais e acompanhe o status dos seus relatos.",
                Icones.usuario(24, Color.WHITE)
        ), 8);

        CartaoArredondado cardPerfil = new CartaoArredondado(Tema.BRANCO, null, 22, true);
        cardPerfil.setPreenchimento(20, 24);
        cardPerfil.setLayout(new BorderLayout(20, 0));

        lblFoto = new AvatarCircular(86);

        String nomeInicial = (usuario != null && usuario.getNome() != null) ? usuario.getNome() : "Usuária";
        lblNome = new JLabel(nomeInicial);
        lblNome.setFont(Tema.fonte(Font.BOLD, 20));
        lblNome.setForeground(Tema.PRIMARIA_ESCURA);

        lblArroba = new JLabel("@" + nomeInicial.toLowerCase().replace(" ", "_"));
        lblArroba.setFont(Tema.fonte(Font.PLAIN, 13));
        lblArroba.setForeground(Tema.TEXTO_SUAVE);

        lblBio = new TextoQuebrado("");
        lblBio.setFont(Tema.fonte(Font.PLAIN, 14));
        lblBio.setForeground(Tema.TEXTO);

        Pilha centroInfo = new Pilha(4);
        centroInfo.adicionar(lblNome, 2);
        centroInfo.adicionar(lblArroba, 8);
        centroInfo.adicionar(lblBio, 0);

        JButton btnEditar = Botoes.primario("Editar perfil", null);
        btnEditar.addActionListener(e -> homeView.abrirEditarPerfil());
        JPanel direita = new JPanel(new BorderLayout());
        direita.setOpaque(false);
        direita.add(btnEditar, BorderLayout.NORTH);

        cardPerfil.add(lblFoto, BorderLayout.WEST);
        cardPerfil.add(centroInfo, BorderLayout.CENTER);
        cardPerfil.add(direita, BorderLayout.EAST);

        pagina.adicionar(cardPerfil, 8);

        JPanel gridMetricas = new JPanel(new GridLayout(1, 3, 14, 0));
        gridMetricas.setOpaque(false);
        gridMetricas.setBorder(new EmptyBorder(0, Tema.MARGEM_SOMBRA, 0, Tema.MARGEM_SOMBRA));

        lblQtdRelatos = new JLabel("0");
        lblQtdAprovados = new JLabel("0");
        lblQtdPendentes = new JLabel("0");

        gridMetricas.add(criarCartaoMetrica(lblQtdRelatos, ehGestor ? "Total de comunicados" : "Total de relatos"));
        gridMetricas.add(criarCartaoMetrica(lblQtdAprovados, ehGestor ? "Aprovados" : "Publicados"));
        gridMetricas.add(criarCartaoMetrica(lblQtdPendentes, "Em análise"));
        pagina.adicionar(gridMetricas, 12);

        JLabel tituloRelatos = new JLabel(ehGestor ? "Meus comunicados" : "Meus relatos");
        tituloRelatos.setFont(Tema.fonte(Font.BOLD, 17));
        tituloRelatos.setForeground(Tema.PRIMARIA_ESCURA);
        tituloRelatos.setBorder(new EmptyBorder(4, Tema.MARGEM_SOMBRA + 2, 0, 0));
        pagina.adicionar(tituloRelatos, 6);
        pagina.adicionar(listaMeusRelatos, 0);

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

    private CartaoArredondado criarCartaoMetrica(JLabel valor, String rotulo) {
        CartaoArredondado card = new CartaoArredondado(Tema.BRANCO, null, 20, true);
        card.setPreenchimento(14, 18);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        valor.setFont(Tema.fonte(Font.BOLD, 22));
        valor.setForeground(Tema.PRIMARIA);
        valor.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel(rotulo);
        sub.setFont(Tema.fonte(Font.BOLD, 12));
        sub.setForeground(Tema.TEXTO_SUAVE);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(valor);
        card.add(Box.createVerticalStrut(2));
        card.add(sub);
        return card;
    }

    private void carregarDados() {
        lblBio.setText("Sem biografia cadastrada.");
        try {
            if (usuario != null && usuario.getIdPessoa() > 0) {
                Perfil perfil = perfilController.carregarPerfil(usuario.getIdPessoa());
                if (perfil != null) {
                    if (perfil.getNomePerfil() != null && !perfil.getNomePerfil().isBlank()) {
                        lblArroba.setText(perfil.getNomePerfil().startsWith("@")
                                ? perfil.getNomePerfil()
                                : "@" + perfil.getNomePerfil());
                    }
                    if (perfil.getBio() != null && !perfil.getBio().isBlank()) {
                        lblBio.setText(perfil.getBio());
                    }
                    if (perfil.getFotoCaminho() != null && !perfil.getFotoCaminho().isBlank()) {
                        File arq = new File(perfil.getFotoCaminho());
                        if (arq.exists()) {
                            lblFoto.setImagem(ImageIO.read(arq));
                        }
                    }
                }

                if (ehGestor) {
                    carregarComunicados();
                    return;
                }

                List<Relato> meus = relatoController.listarRelatosDoAluno(usuario.getIdPessoa());
                if (meus == null) meus = new ArrayList<>();

                int aprovados = 0;
                int pendentes = 0;
                List<CartaoArredondado> cartoes = new ArrayList<>();

                for (Relato r : meus) {
                    if (r.getStatus() == StatusRelato.APROVADO) aprovados++;
                    else pendentes++;
                    cartoes.add(criarMiniCardRelato(r));
                }

                lblQtdRelatos.setText(String.valueOf(meus.size()));
                lblQtdAprovados.setText(String.valueOf(aprovados));
                lblQtdPendentes.setText(String.valueOf(pendentes));
                listaMeusRelatos.setItens(cartoes, "Você ainda não publicou nenhum relato.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar dados do perfil: " + e.getMessage());
        }
    }

    private void carregarComunicados() {
        List<Comunicado> meus = comunicadoController.listarPorAutor(usuario.getIdPessoa());
        if (meus == null) meus = new ArrayList<>();

        int aprovados = 0;
        int pendentes = 0;
        List<CartaoArredondado> cartoes = new ArrayList<>();

        for (Comunicado c : meus) {
            if (Comunicado.APROVADO.equalsIgnoreCase(c.getStatus())) aprovados++;
            else if (Comunicado.PENDENTE.equalsIgnoreCase(c.getStatus())) pendentes++;
            cartoes.add(criarMiniCardComunicado(c));
        }

        lblQtdRelatos.setText(String.valueOf(meus.size()));
        lblQtdAprovados.setText(String.valueOf(aprovados));
        lblQtdPendentes.setText(String.valueOf(pendentes));
        listaMeusRelatos.setItens(cartoes, "Você ainda não enviou nenhum comunicado.");
    }

    private CartaoArredondado criarMiniCardComunicado(Comunicado c) {
        CartaoArredondado card = new CartaoArredondado(Tema.BRANCO, null, 20, true);
        card.setPreenchimento(16, 20);
        card.setLayout(new BorderLayout(14, 0));

        JLabel titulo = new JLabel(c.getTitulo());
        titulo.setFont(Tema.fonte(Font.BOLD, 16));
        titulo.setForeground(Tema.PRIMARIA_ESCURA);

        JLabel meta = new JLabel(c.getDataPublicacao() != null
                ? "Enviado em " + c.getDataPublicacao().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : "");
        meta.setFont(Tema.fonte(Font.PLAIN, 12));
        meta.setForeground(Tema.TEXTO_SUAVE);

        TextoQuebrado desc = new TextoQuebrado(c.getConteudo());
        desc.setFont(Tema.fonte(Font.PLAIN, 14));
        desc.setForeground(Tema.TEXTO);

        String texto;
        Color cor;
        if (Comunicado.APROVADO.equalsIgnoreCase(c.getStatus())) {
            texto = "APROVADO";
            cor = Tema.APROVADO;
        } else if (Comunicado.REPROVADO.equalsIgnoreCase(c.getStatus())) {
            texto = "REPROVADO";
            cor = Tema.REPROVADO;
        } else {
            texto = "EM ANÁLISE";
            cor = Tema.PENDENTE;
        }

        JPanel dir = new JPanel(new BorderLayout());
        dir.setOpaque(false);
        dir.add(new Selo(texto, cor), BorderLayout.NORTH);

        card.add(new Pilha(0).adicionar(titulo, 2).adicionar(meta, 6).adicionar(desc, 0), BorderLayout.CENTER);
        card.add(dir, BorderLayout.EAST);
        return card;
    }

    private CartaoArredondado criarMiniCardRelato(Relato r) {
        CartaoArredondado card = new CartaoArredondado(Tema.BRANCO, null, 20, true);
        card.setPreenchimento(16, 20);
        card.setLayout(new BorderLayout(14, 0));

        JLabel titulo = new JLabel(r.getTitulo() != null ? r.getTitulo() : "Relato");
        titulo.setFont(Tema.fonte(Font.BOLD, 16));
        titulo.setForeground(Tema.PRIMARIA_ESCURA);

        String cat = r.getCategoria() != null ? r.getCategoria().name().replace("_", " ") : "GERAL";
        JLabel meta = new JLabel(cat + (r.getData() != null ? "  ·  " + r.getData() : ""));
        meta.setFont(Tema.fonte(Font.PLAIN, 12));
        meta.setForeground(Tema.TEXTO_SUAVE);

        TextoQuebrado desc = new TextoQuebrado(r.getDescricao());
        desc.setFont(Tema.fonte(Font.PLAIN, 14));
        desc.setForeground(Tema.TEXTO);

        String statusStr = r.getStatus() != null ? r.getStatus().name() : "PENDENTE";
        Color corStatus = r.getStatus() == StatusRelato.APROVADO ? Tema.APROVADO : Tema.PENDENTE;
        Selo selo = new Selo(statusStr, corStatus);

        JPanel dir = new JPanel(new BorderLayout());
        dir.setOpaque(false);
        dir.add(selo, BorderLayout.NORTH);

        card.add(new Pilha(0).adicionar(titulo, 2).adicionar(meta, 6).adicionar(desc, 0), BorderLayout.CENTER);
        card.add(dir, BorderLayout.EAST);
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