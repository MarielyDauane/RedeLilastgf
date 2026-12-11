package view.Comunicado;

import controller.ComunicadoController;
import model.Comunicado;
import model.Usuario;
import view.Voluntario.EstiloLilas;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Comunicados do próprio autor, com o status de cada um
 * (aguardando aprovação, aprovado ou reprovado).
 */
public class PainelMeusComunicados extends JPanel {

    public PainelMeusComunicados(Usuario usuario) {
        setLayout(new BorderLayout());
        setOpaque(false);

        EstiloLilas.ListaVertical conteudo = EstiloLilas.listaVertical();
        conteudo.add(EstiloLilas.banner("Meus comunicados",
                "Acompanhe o status dos comunicados que você enviou.", EstiloLilas.ICONE_BALAO));
        conteudo.add(Box.createVerticalStrut(14));
        preencher(conteudo, usuario, Integer.MAX_VALUE);

        add(EstiloLilas.tela(conteudo), BorderLayout.CENTER);
    }

    /** Seção compacta (os mais recentes) para ficar embaixo do formulário de publicar. */
    public static JComponent secaoStatus(Usuario usuario, int limite) {
        EstiloLilas.ListaVertical secao = EstiloLilas.listaVertical();
        secao.add(EstiloLilas.tituloSecao("Status dos meus comunicados"));
        secao.add(Box.createVerticalStrut(10));
        preencher(secao, usuario, limite);
        return secao;
    }

    private static void preencher(EstiloLilas.ListaVertical lista, Usuario usuario, int limite) {
        List<Comunicado> meus = new ComunicadoController().listarPorAutor(usuario.getIdPessoa());

        if (meus.isEmpty()) {
            lista.add(EstiloLilas.vazio("Você ainda não enviou nenhum comunicado."));
            return;
        }

        int mostrados = 0;
        for (Comunicado c : meus) {
            if (mostrados >= limite) {
                break;
            }
            lista.add(criarCard(c));
            lista.add(Box.createVerticalStrut(12));
            mostrados++;
        }

        if (meus.size() > mostrados) {
            lista.add(EstiloLilas.textoSecundario(
                    "Mostrando os " + mostrados + " mais recentes. Veja todos na aba \"Meus comunicados\".", 12));
        }
    }

    private static JPanel criarCard(Comunicado c) {
        JPanel card = EstiloLilas.card(16);
        card.setLayout(new BorderLayout(0, 8));

        JLabel lblTitulo = new JLabel(c.getTitulo());
        lblTitulo.setFont(EstiloLilas.fonte(Font.BOLD, 17));
        lblTitulo.setForeground(EstiloLilas.ROXO_ESCURO);

        JPanel direita = new JPanel(new BorderLayout());
        direita.setOpaque(false);
        direita.add(criarPilulaStatus(c.getStatus()), BorderLayout.NORTH);

        JPanel topo = new JPanel(new BorderLayout(12, 0));
        topo.setOpaque(false);
        topo.add(lblTitulo, BorderLayout.CENTER);
        topo.add(direita, BorderLayout.EAST);

        String data = c.getDataPublicacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        JLabel lblRodape = EstiloLilas.textoSecundario("Enviado em " + data, 12);

        card.add(topo, BorderLayout.NORTH);
        card.add(EstiloLilas.textoLeitura(c.getConteudo(), 14), BorderLayout.CENTER);
        card.add(lblRodape, BorderLayout.SOUTH);
        return card;
    }

    private static JLabel criarPilulaStatus(String status) {
        if (Comunicado.APROVADO.equalsIgnoreCase(status)) {
            return EstiloLilas.pilula("APROVADO", new Color(220, 252, 231), new Color(22, 101, 52));
        }
        if (Comunicado.REPROVADO.equalsIgnoreCase(status)) {
            return EstiloLilas.pilula("REPROVADO", new Color(254, 226, 226), new Color(153, 27, 27));
        }
        return EstiloLilas.pilula("AGUARDANDO APROVAÇÃO", new Color(255, 243, 205), new Color(133, 100, 4));
    }
}
