package view.Voluntario;

import controller.VoluntarioController;
import model.Voluntario;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class PainelPerfisVoluntarios extends JPanel {

    private final VoluntarioController controller = new VoluntarioController();

    private JTextField txtBusca;
    private EstiloLilas.ListaVertical listaCards;
    private List<Voluntario> voluntarios = new ArrayList<>();

    public PainelPerfisVoluntarios() {
        setLayout(new BorderLayout());
        setOpaque(false);

        EstiloLilas.ListaVertical conteudo = EstiloLilas.listaVertical();
        conteudo.add(EstiloLilas.banner("Voluntários",
                "Pessoas que podem te acolher e orientar. Entre em contato quando precisar.",
                EstiloLilas.ICONE_GRUPO));
        conteudo.add(Box.createVerticalStrut(12));

        txtBusca = EstiloLilas.campo("Buscar voluntário por nome");
        txtBusca.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                atualizarCards();
            }
        });
        conteudo.add(txtBusca);
        conteudo.add(Box.createVerticalStrut(14));

        listaCards = EstiloLilas.listaVertical();
        conteudo.add(listaCards);

        add(EstiloLilas.tela(conteudo), BorderLayout.CENTER);

        voluntarios = controller.listarVoluntarios();
        atualizarCards();
    }

    private void atualizarCards() {
        listaCards.removeAll();
        String termo = txtBusca.getText().trim().toLowerCase();

        for (Voluntario v : voluntarios) {
            boolean bate = termo.isEmpty()
                    || (v.getNome() != null && v.getNome().toLowerCase().contains(termo));

            if (bate) {
                listaCards.add(criarCard(v));
                listaCards.add(Box.createVerticalStrut(12));
            }
        }

        if (listaCards.getComponentCount() == 0) {
            listaCards.add(EstiloLilas.vazio("Nenhum voluntário encontrado."));
        }

        listaCards.revalidate();
        listaCards.repaint();
    }

    private JPanel criarCard(Voluntario v) {
        JPanel card = EstiloLilas.card(16);
        card.setLayout(new BorderLayout(20, 0));

        JComponent avatar = EstiloLilas.avatarInicial(v.getNome(), 84);

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.setOpaque(false);
        esquerda.add(avatar, BorderLayout.NORTH);

        String telefone = v.getContato() != null && !v.getContato().trim().isEmpty()
                ? v.getContato() : "Não informado";
        String bio = v.getBiografia() != null && !v.getBiografia().trim().isEmpty()
                ? v.getBiografia() : "Este voluntário ainda não escreveu uma apresentação.";

        JLabel lblNome = new JLabel(v.getNome());
        lblNome.setFont(EstiloLilas.fonte(Font.BOLD, 18));
        lblNome.setForeground(EstiloLilas.ROXO_ESCURO);

        JLabel lblEmail = EstiloLilas.textoSecundario("E-mail: " + v.getEmail(), 13);
        JLabel lblTelefone = EstiloLilas.textoSecundario("Telefone: " + telefone, 13);
        JTextArea txtBio = EstiloLilas.textoLeitura(bio, 13);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        for (JComponent c : new JComponent[]{lblNome, lblEmail, lblTelefone, txtBio}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        info.add(lblNome);
        info.add(Box.createVerticalStrut(3));
        info.add(lblEmail);
        info.add(lblTelefone);
        info.add(Box.createVerticalStrut(8));
        info.add(txtBio);

        card.add(esquerda, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);

        return card;
    }
}