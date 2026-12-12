package view.Comunicado;

import controller.ComunicadoController;
import model.Comunicado;
import model.Usuario;
import view.Voluntario.EstiloLilas;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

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

        JPanel topo = new JPanel(new BorderLayout(12, 0));
        topo.setOpaque(false);
        topo.add(lblTitulo, BorderLayout.CENTER);

        String data = c.getDataPublicacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        JLabel lblRodape = EstiloLilas.textoSecundario("Enviado em " + data, 12);

        card.add(topo, BorderLayout.NORTH);
        card.add(EstiloLilas.textoLeitura(c.getConteudo(), 14), BorderLayout.CENTER);
        card.add(lblRodape, BorderLayout.SOUTH);
        return card;
    }
}
