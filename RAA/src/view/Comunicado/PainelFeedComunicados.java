package view.Comunicado;

import controller.ComunicadoController;
import model.Comunicado;
import view.Voluntario.EstiloLilas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PainelFeedComunicados extends JPanel {

    private final ComunicadoController controller = new ComunicadoController();

    private JTextField txtBusca;
    private EstiloLilas.ListaVertical listaCards;
    private List<Comunicado> comunicados = new ArrayList<>();

    public PainelFeedComunicados() {
        setLayout(new BorderLayout());
        setOpaque(false);

        EstiloLilas.ListaVertical conteudo = EstiloLilas.listaVertical();
        conteudo.add(EstiloLilas.banner("Comunicados",
                "Avisos e informações publicados para a comunidade.", EstiloLilas.ICONE_BALAO));
        conteudo.add(Box.createVerticalStrut(10));

        txtBusca = EstiloLilas.campo("Buscar comunicados por palavra-chave, título ou autor");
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

        comunicados = controller.listarPublicados();
        atualizarCards();
    }

    private void atualizarCards() {
        listaCards.removeAll();
        String termo = txtBusca.getText().trim().toLowerCase();

        for (Comunicado c : comunicados) {
            boolean bate = termo.isEmpty()
                    || c.getTitulo().toLowerCase().contains(termo)
                    || c.getConteudo().toLowerCase().contains(termo)
                    || c.getAutor().getNome().toLowerCase().contains(termo);

            if (bate) {
                listaCards.add(criarCard(c));
                listaCards.add(Box.createVerticalStrut(12));
            }
        }

        if (listaCards.getComponentCount() == 0) {
            listaCards.add(EstiloLilas.vazio("Nenhum comunicado encontrado."));
        }

        listaCards.revalidate();
        listaCards.repaint();
    }

    private JPanel criarCard(Comunicado c) {
        JPanel card = EstiloLilas.card(16);
        card.setLayout(new BorderLayout(0, 8));

        JLabel lblTitulo = new JLabel(c.getTitulo());
        lblTitulo.setFont(EstiloLilas.fonte(Font.BOLD, 17));
        lblTitulo.setForeground(EstiloLilas.ROXO_ESCURO);

        JLabel tag = EstiloLilas.pilula(textoDoTipo(c.getAutor().getTipo()),
                new Color(243, 232, 255), EstiloLilas.ROXO);

        JPanel direita = new JPanel(new BorderLayout());
        direita.setOpaque(false);
        direita.add(tag, BorderLayout.NORTH);

        JPanel topo = new JPanel(new BorderLayout(12, 0));
        topo.setOpaque(false);
        topo.add(lblTitulo, BorderLayout.CENTER);
        topo.add(direita, BorderLayout.EAST);

        String data = c.getDataPublicacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        JLabel lblRodape = EstiloLilas.textoSecundario("Publicado por " + c.getAutor().getNome() + "  •  " + data, 12);

        card.add(topo, BorderLayout.NORTH);
        card.add(EstiloLilas.textoLeitura(c.getConteudo(), 14), BorderLayout.CENTER);
        card.add(lblRodape, BorderLayout.SOUTH);

        return card;
    }

    private String textoDoTipo(String tipo) {
        if ("VOLUNTARIO".equalsIgnoreCase(tipo)) {
            return "VOLUNTÁRIO";
        }
        if ("GESTOR_INSTITUCIONAL".equalsIgnoreCase(tipo)) {
            return "GESTOR INSTITUCIONAL";
        }
        if ("ADMINISTRADOR".equalsIgnoreCase(tipo)) {
            return "ADMINISTRADOR";
        }
        return "COMUNICADO";
    }
}