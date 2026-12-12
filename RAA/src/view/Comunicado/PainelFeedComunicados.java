package view.Comunicado;

import controller.ComunicadoController;
import model.Comunicado;
import view.Aluno.LogoRedeLilas;
import view.Componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PainelFeedComunicados extends JPanel {
    private final ComunicadoController controller = new ComunicadoController();

    private final JTextField txtBusca = new JTextField();
    private final ListaVertical listaCards = new ListaVertical();
    private List<Comunicado> comunicados = new ArrayList<>();

    public PainelFeedComunicados() {
        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO_APP);

        montarPagina();
        carregarComunicados();
    }

    private void montarPagina() {
        Pilha pagina = new Pilha(0);

        pagina.adicionar(LogoRedeLilas.criarBannerHorizontal(
                "Comunicados",
                "Avisos e informações publicados para a comunidade.",
                Icones.megafone(24, Color.WHITE)
        ), 8);

        txtBusca.putClientProperty("JTextField.placeholderText", "Buscar comunicados por palavra-chave, título ou autor");
        txtBusca.setMargin(new Insets(9, 14, 9, 14));
        txtBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { atualizarCards(); }
            @Override public void removeUpdate(DocumentEvent e) { atualizarCards(); }
            @Override public void changedUpdate(DocumentEvent e) { atualizarCards(); }
        });

        JPanel campoComMargem = new JPanel(new BorderLayout());
        campoComMargem.setOpaque(false);
        campoComMargem.setBorder(new EmptyBorder(0, Tema.MARGEM_SOMBRA, 0, Tema.MARGEM_SOMBRA));
        campoComMargem.add(txtBusca, BorderLayout.CENTER);

        pagina.adicionar(campoComMargem, 8);
        pagina.adicionar(listaCards, 0);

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

    private void carregarComunicados() {
        try {
            List<Comunicado> lista = controller.listarPublicados();
            comunicados = (lista != null) ? lista : new ArrayList<>();
        } catch (Exception e) {
            comunicados = new ArrayList<>();
            JOptionPane.showMessageDialog(this, "Erro ao carregar comunicados: " + e.getMessage());
        }
        atualizarCards();
    }

    private void atualizarCards() {
        String termo = normalizar(txtBusca.getText());
        List<CartaoArredondado> cartoes = new ArrayList<>();

        for (Comunicado c : comunicados) {
            String titulo = c.getTitulo() != null ? c.getTitulo() : "";
            String conteudo = c.getConteudo() != null ? c.getConteudo() : "";
            String autorNome = (c.getAutor() != null && c.getAutor().getNome() != null) ? c.getAutor().getNome() : "";

            boolean bate = termo.isEmpty()
                    || normalizar(titulo).contains(termo)
                    || normalizar(conteudo).contains(termo)
                    || normalizar(autorNome).contains(termo);

            if (bate) {
                cartoes.add(criarCard(c));
            }
        }

        listaCards.setItens(cartoes, "Nenhum comunicado encontrado.");
    }

    private CartaoArredondado criarCard(Comunicado c) {
        CartaoArredondado card = new CartaoArredondado(Tema.BRANCO, null, 22, true);
        card.setPreenchimento(18, 22);
        card.setLayout(new BorderLayout(16, 0));

        String autorNome = (c.getAutor() != null && c.getAutor().getNome() != null)
                ? c.getAutor().getNome()
                : "Equipe Rede Lilás";
        String tipoAutor = (c.getAutor() != null && c.getAutor().getTipo() != null)
                ? c.getAutor().getTipo()
                : "";

        Color[] par = Tema.parMedalha(autorNome);
        JPanel badge = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, par[0], getWidth(), getHeight(), par[1]));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(52, 52));
        badge.add(new JLabel(Icones.megafone(24, Color.WHITE)));

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.setOpaque(false);
        esquerda.add(badge, BorderLayout.NORTH);

        JLabel lblTitulo = new JLabel(c.getTitulo() != null && !c.getTitulo().isBlank() ? c.getTitulo() : "Comunicado");
        lblTitulo.setFont(Tema.fonte(Font.BOLD, 17));
        lblTitulo.setForeground(Tema.PRIMARIA_ESCURA);

        String data = c.getDataPublicacao() != null
                ? c.getDataPublicacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : "";
        JLabel lblMeta = new JLabel("Publicado por " + autorNome + (data.isEmpty() ? "" : "  ·  " + data));
        lblMeta.setFont(Tema.fonte(Font.PLAIN, 13));
        lblMeta.setForeground(Tema.TEXTO_SUAVE);

        TextoQuebrado textoConteudo = new TextoQuebrado(c.getConteudo());
        textoConteudo.setFont(Tema.fonte(Font.PLAIN, 14));
        textoConteudo.setForeground(Tema.TEXTO);

        Pilha centro = new Pilha(4);
        centro.adicionar(lblTitulo, 2);
        centro.adicionar(lblMeta, 8);
        centro.adicionar(textoConteudo, 0);

        Selo selo = new Selo(textoDoTipo(tipoAutor), Tema.PRIMARIA);
        JPanel direita = new JPanel(new BorderLayout());
        direita.setOpaque(false);
        direita.add(selo, BorderLayout.NORTH);

        card.add(esquerda, BorderLayout.WEST);
        card.add(centro, BorderLayout.CENTER);
        card.add(direita, BorderLayout.EAST);

        return card;
    }

    private String textoDoTipo(String tipo) {
        if ("VOLUNTARIO".equalsIgnoreCase(tipo)) {
            return "VOLUNTÁRIO";
        }
        if ("GESTOR_INSTITUCIONAL".equalsIgnoreCase(tipo) || "GESTOR".equalsIgnoreCase(tipo)) {
            return "GESTOR INSTITUCIONAL";
        }
        if ("ADMINISTRADOR".equalsIgnoreCase(tipo)) {
            return "ADMINISTRADOR";
        }
        return "COMUNICADO";
    }

    private static String normalizar(String s) {
        return Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase().trim();
    }
}
