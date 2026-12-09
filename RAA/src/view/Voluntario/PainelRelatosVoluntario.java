package view.Voluntario;

import controller.RelatoController;
import model.Relato;
import model.StatusRelato;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class PainelRelatosVoluntario extends JPanel {

    private final RelatoController relatoController = new RelatoController();

    private JTextField txtBusca;
    private EstiloLilas.ListaVertical listaCards;
    private String categoriaSelecionada = "TODAS";
    private List<Relato> listaRelatos = new ArrayList<>();

    public PainelRelatosVoluntario() {
        setLayout(new BorderLayout());
        setOpaque(false);

        EstiloLilas.ListaVertical conteudo = EstiloLilas.listaVertical();
        conteudo.add(EstiloLilas.banner("Relatos",
                "Acompanhe os relatos aprovados pela rede de acolhimento.", EstiloLilas.ICONE_BALAO));
        conteudo.add(Box.createVerticalStrut(12));
        conteudo.add(montarFiltros());
        conteudo.add(Box.createVerticalStrut(12));

        txtBusca = EstiloLilas.campo("Buscar relatos por palavra-chave ou título");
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

        carregarRelatos();
    }

    private JPanel montarFiltros() {
        JPanel barra = new JPanel();
        barra.setLayout(new BoxLayout(barra, BoxLayout.X_AXIS));
        barra.setOpaque(false);

        String[][] filtros = {
                {"TODAS", "Todas"},
                {"ASSEDIO_MORAL", "Assédio Moral"},
                {"ASSEDIO_SEXUAL", "Assédio Sexual"},
                {"DISCRIMINACAO", "Discriminação"},
                {"OPRESSAO", "Opressão"},
                {"OUTRO", "Outros"}
        };

        List<JButton> botoes = new ArrayList<>();
        for (String[] f : filtros) {
            JButton chip = EstiloLilas.chip(f[1], f[0].equals("TODAS"));

            chip.addActionListener(e -> {
                categoriaSelecionada = f[0];
                for (JButton b : botoes) {
                    EstiloLilas.marcarChip(b, false);
                }
                EstiloLilas.marcarChip(chip, true);
                atualizarCards();
            });

            botoes.add(chip);
            barra.add(chip);
            barra.add(Box.createHorizontalStrut(8));
        }
        barra.add(Box.createHorizontalGlue());
        return barra;
    }


    private void carregarRelatos() {
        listaRelatos = new ArrayList<>();

        for (Relato r : relatoController.mostrarRelatos()) {
            if (r.getStatus() == StatusRelato.APROVADO) {
                listaRelatos.add(r);
            }
        }
        atualizarCards();
    }

    private void atualizarCards() {
        listaCards.removeAll();
        String termo = txtBusca.getText().trim().toLowerCase();

        for (Relato r : listaRelatos) {
            boolean bateCategoria = categoriaSelecionada.equals("TODAS")
                    || (r.getCategoria() != null && r.getCategoria().name().equals(categoriaSelecionada));

            boolean bateBusca = termo.isEmpty()
                    || (r.getDescricao() != null && r.getDescricao().toLowerCase().contains(termo))
                    || (r.getTitulo() != null && r.getTitulo().toLowerCase().contains(termo));

            if (bateCategoria && bateBusca) {
                listaCards.add(criarCard(r));
                listaCards.add(Box.createVerticalStrut(12));
            }
        }

        if (listaCards.getComponentCount() == 0) {
            listaCards.add(EstiloLilas.vazio("Nenhum relato aprovado encontrado para este filtro."));
        }

        listaCards.revalidate();
        listaCards.repaint();
    }

    private JPanel criarCard(Relato relato) {
        JPanel card = EstiloLilas.card(16);
        card.setLayout(new BorderLayout(0, 8));

        String nomeExibicao = relato.isUsuarioAnonimo() || relato.getAutor() == null
                ? "Usuária Anônima"
                : relato.getAutor().getNome();

        JLabel lblAutor = new JLabel(nomeExibicao + "  •  " + relato.getData());
        lblAutor.setFont(EstiloLilas.fonte(Font.BOLD, 14));
        lblAutor.setForeground(EstiloLilas.ROXO_ESCURO);

        String categoria = relato.getCategoria() != null
                ? relato.getCategoria().name().replace("_", " ") : "GERAL";
        JLabel tag = EstiloLilas.pilula(categoria, new Color(243, 232, 255), EstiloLilas.ROXO);

        JPanel direita = new JPanel(new BorderLayout());
        direita.setOpaque(false);
        direita.add(tag, BorderLayout.NORTH);

        JPanel topo = new JPanel(new BorderLayout(12, 0));
        topo.setOpaque(false);
        topo.add(lblAutor, BorderLayout.CENTER);
        topo.add(direita, BorderLayout.EAST);

        JLabel lblLocal = EstiloLilas.textoSecundario(
                "Local: " + (relato.getLocal() != null ? relato.getLocal() : "UNIFESSPA"), 12);

        card.add(topo, BorderLayout.NORTH);
        card.add(EstiloLilas.textoLeitura(relato.getDescricao(), 14), BorderLayout.CENTER);
        card.add(lblLocal, BorderLayout.SOUTH);

        return card;
    }
}