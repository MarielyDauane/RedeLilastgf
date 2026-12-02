package view.Comunicado;

import com.formdev.flatlaf.FlatClientProperties;
import controller.ComunicadoController;
import model.Comunicado;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PainelFeedComunicados extends JPanel {

    private static final Color COR_FUNDO = new Color(248, 243, 252);
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);
    private static final Color COR_TEXTO_TITULO = new Color(59, 13, 96);
    private static final Color COR_TEXTO_SEC = new Color(115, 95, 135);

    private final ComunicadoController controller = new ComunicadoController();

    private JTextField txtBusca;
    private JPanel painelLista;
    private List<Comunicado> comunicados = new ArrayList<>();

    public PainelFeedComunicados() {
        setLayout(new BorderLayout(0, 14));
        setBackground(COR_FUNDO);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        montarTopo();
        montarLista();

        comunicados = controller.listarPublicados();
        atualizarCards();
    }

    private void montarTopo() {
        JPanel topo = new JPanel(new BorderLayout(14, 0));
        topo.setOpaque(false);

        JLabel titulo = new JLabel("Comunicados");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(COR_TEXTO_TITULO);

        txtBusca = new JTextField();
        txtBusca.setPreferredSize(new Dimension(240, 38));
        txtBusca.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBusca.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar por palavras-chave...");
        txtBusca.putClientProperty(FlatClientProperties.STYLE,
                "arc: 18; background: #FFFFFF; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; margin: 0,12,0,12;");
        txtBusca.addActionListener(e -> atualizarCards());

        topo.add(titulo, BorderLayout.WEST);
        topo.add(txtBusca, BorderLayout.EAST);

        add(topo, BorderLayout.NORTH);
    }

    private void montarLista() {
        painelLista = new JPanel();
        painelLista.setLayout(new BoxLayout(painelLista, BoxLayout.Y_AXIS));
        painelLista.setBackground(COR_FUNDO);

        JScrollPane scroll = new JScrollPane(painelLista);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);
    }

    private void atualizarCards() {
        painelLista.removeAll();
        String termo = txtBusca.getText().trim().toLowerCase();

        for (Comunicado c : comunicados) {
            boolean bate = termo.isEmpty()
                    || (c.getTitulo() != null && c.getTitulo().toLowerCase().contains(termo))
                    || (c.getConteudo() != null && c.getConteudo().toLowerCase().contains(termo));

            if (bate) {
                painelLista.add(criarCard(c));
                painelLista.add(Box.createVerticalStrut(12));
            }
        }

        if (painelLista.getComponentCount() == 0) {
            JLabel vazio = new JLabel("Nenhum comunicado encontrado.");
            vazio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            vazio.setForeground(COR_TEXTO_SEC);
            painelLista.add(vazio);
        }

        painelLista.revalidate();
        painelLista.repaint();
    }

    private JPanel criarCard(Comunicado c) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        card.setBorder(new EmptyBorder(18, 22, 16, 22));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 20;");

        JLabel lblTitulo = new JLabel(c.getTitulo());
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(COR_TEXTO_TITULO);

        JLabel tag = new JLabel(textoDoTipo(c.getAutor().getTipo()));
        tag.setFont(new Font("Segoe UI", Font.BOLD, 11));
        tag.setForeground(COR_PRIMARIA);
        tag.setOpaque(true);
        tag.setBackground(new Color(243, 232, 255));
        tag.setBorder(new EmptyBorder(4, 10, 4, 10));

        JPanel topoCard = new JPanel(new BorderLayout());
        topoCard.setOpaque(false);
        topoCard.add(lblTitulo, BorderLayout.WEST);
        topoCard.add(tag, BorderLayout.EAST);

        JTextArea txtConteudo = new JTextArea(c.getConteudo());
        txtConteudo.setEditable(false);
        txtConteudo.setLineWrap(true);
        txtConteudo.setWrapStyleWord(true);
        txtConteudo.setOpaque(false);
        txtConteudo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtConteudo.setForeground(new Color(55, 45, 70));

        String data = c.getDataPublicacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        JLabel lblRodape = new JLabel("Publicado por " + c.getAutor().getNome() + "  •  " + data);
        lblRodape.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRodape.setForeground(COR_TEXTO_SEC);

        card.add(topoCard, BorderLayout.NORTH);
        card.add(txtConteudo, BorderLayout.CENTER);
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
