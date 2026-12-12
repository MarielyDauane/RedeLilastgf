package view.Voluntario;

import controller.VoluntarioController;
import model.Voluntario;
import view.Aluno.LogoRedeLilas;
import view.Componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class PainelPerfisVoluntarios extends JPanel {
    private final VoluntarioController controller = new VoluntarioController();

    private final JTextField txtBusca = new JTextField();
    private final ListaVertical listaCards = new ListaVertical();
    private List<Voluntario> voluntarios = new ArrayList<>();

    public PainelPerfisVoluntarios() {
        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO_APP);

        montarPagina();
        carregarVoluntarios();
    }

    private void montarPagina() {
        Pilha pagina = new Pilha(0);

        pagina.adicionar(LogoRedeLilas.criarBannerHorizontal(
                "Nossos voluntários",
                "Pessoas que podem te acolher e orientar. Entre em contato quando precisar.",
                Icones.grupo(24, Color.WHITE)
        ), 8);

        txtBusca.putClientProperty("JTextField.placeholderText", "Buscar voluntário por nome");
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

    private void carregarVoluntarios() {
        try {
            List<Voluntario> lista = controller.listarVoluntarios();
            voluntarios = (lista != null) ? lista : new ArrayList<>();
        } catch (Exception e) {
            voluntarios = new ArrayList<>();
            JOptionPane.showMessageDialog(this, "Erro ao carregar voluntários: " + e.getMessage());
        }
        atualizarCards();
    }

    private void atualizarCards() {
        String termo = normalizar(txtBusca.getText());
        List<CartaoArredondado> cartoes = new ArrayList<>();

        for (Voluntario v : voluntarios) {
            boolean bate = termo.isEmpty()
                    || (v.getNome() != null && normalizar(v.getNome()).contains(termo));

            if (bate) {
                cartoes.add(criarCard(v));
            }
        }

        listaCards.setItens(cartoes, "Nenhum voluntário encontrado.");
    }

    private CartaoArredondado criarCard(Voluntario v) {
        CartaoArredondado card = new CartaoArredondado(Tema.BRANCO, null, 22, true);
        card.setPreenchimento(18, 22);
        card.setLayout(new BorderLayout(18, 0));

        String nome = (v.getNome() != null && !v.getNome().isBlank()) ? v.getNome() : "Voluntário(a)";
        Color[] par = Tema.parMedalha(nome);
        String iniciais = extrairIniciais(nome);

        JPanel avatar = new JPanel(new GridBagLayout()) {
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
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(64, 64));
        JLabel lblIniciais = new JLabel(iniciais);
        lblIniciais.setFont(Tema.fonte(Font.BOLD, 20));
        lblIniciais.setForeground(Color.WHITE);
        avatar.add(lblIniciais);

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.setOpaque(false);
        esquerda.add(avatar, BorderLayout.NORTH);

        String telefone = (v.getContato() != null && !v.getContato().trim().isEmpty())
                ? v.getContato() : "Não informado";
        String bio = (v.getBiografia() != null && !v.getBiografia().trim().isEmpty())
                ? v.getBiografia() : "Este voluntário ainda não escreveu uma apresentação.";

        JLabel lblNome = new JLabel(nome);
        lblNome.setFont(Tema.fonte(Font.BOLD, 18));
        lblNome.setForeground(Tema.PRIMARIA_ESCURA);

        JLabel lblContato = new JLabel("E-mail: " + (v.getEmail() != null ? v.getEmail() : "Não informado")
                + "   ·   Telefone: " + telefone);
        lblContato.setFont(Tema.fonte(Font.PLAIN, 13));
        lblContato.setForeground(Tema.TEXTO_SUAVE);

        TextoQuebrado txtBio = new TextoQuebrado(bio);
        txtBio.setFont(Tema.fonte(Font.PLAIN, 14));
        txtBio.setForeground(Tema.TEXTO);

        Pilha info = new Pilha(4);
        info.adicionar(lblNome, 2);
        info.adicionar(lblContato, 8);
        info.adicionar(txtBio, 0);

        Selo selo = new Selo("VOLUNTÁRIO(A)", Tema.PRIMARIA);
        JPanel direita = new JPanel(new BorderLayout());
        direita.setOpaque(false);
        direita.add(selo, BorderLayout.NORTH);

        card.add(esquerda, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(direita, BorderLayout.EAST);

        return card;
    }

    private static String extrairIniciais(String nome) {
        String[] partes = nome.trim().split("\\s+");
        if (partes.length == 0 || partes[0].isEmpty()) return "V";
        if (partes.length == 1) return partes[0].substring(0, 1).toUpperCase();
        return (partes[0].substring(0, 1) + partes[partes.length - 1].substring(0, 1)).toUpperCase();
    }

    private static String normalizar(String s) {
        return Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase().trim();
    }
}
