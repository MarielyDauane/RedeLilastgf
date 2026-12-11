package view.Gestor;

import controller.ComunicadoController;
import controller.GestorController;
import model.Comunicado;
import model.GestorInstitucional;
import model.Usuario;
import view.Voluntario.EstiloLilas;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Perfil do gestor institucional: dados pessoais, números e os comunicados dele. */
public class PainelPerfilGestor extends JPanel {

    private final Usuario usuario;
    private final HomeGestorView home;
    private final GestorController gestorController = new GestorController();
    private final ComunicadoController comunicadoController = new ComunicadoController();

    private EstiloLilas.ListaVertical listaComunicados;
    private JLabel lblTotal;
    private JLabel lblUltimo;

    public PainelPerfilGestor(Usuario usuario, HomeGestorView home) {
        this.usuario = usuario;
        this.home = home;

        setLayout(new BorderLayout());
        setOpaque(false);

        GestorInstitucional dados = gestorController.mostrarInfos(usuario.getIdPessoa());

        EstiloLilas.ListaVertical conteudo = EstiloLilas.listaVertical();

        conteudo.add(EstiloLilas.banner("Meu perfil",
                "Gerencie suas informações e acompanhe seus comunicados.", EstiloLilas.ICONE_PESSOA));
        conteudo.add(Box.createVerticalStrut(10));
        conteudo.add(montarCardPerfil(dados));
        conteudo.add(Box.createVerticalStrut(14));
        conteudo.add(montarNumeros());
        conteudo.add(Box.createVerticalStrut(18));
        conteudo.add(EstiloLilas.tituloSecao("Meus comunicados"));
        conteudo.add(Box.createVerticalStrut(10));

        listaComunicados = EstiloLilas.listaVertical();
        conteudo.add(listaComunicados);

        add(EstiloLilas.tela(conteudo), BorderLayout.CENTER);

        carregarComunicados();
    }

    private static String valor(String texto) {
        return texto != null && !texto.trim().isEmpty() ? texto : "Não informado";
    }

    private JPanel montarCardPerfil(GestorInstitucional dados) {
        JPanel card = EstiloLilas.card(18);
        card.setLayout(new BorderLayout(22, 0));

        String nome = dados != null ? dados.getNome() : usuario.getNome();
        String email = dados != null ? dados.getEmail() : usuario.getEmail();
        String telefone = dados != null ? valor(dados.getTelefone()) : "Não informado";
        String cargo = dados != null ? valor(dados.getCargo()) : "Não informado";
        String cidade = dados != null && dados.getCidade() != null ? valor(dados.getCidade().getNome()) : "Não informada";

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.setOpaque(false);
        esquerda.add(EstiloLilas.avatarInicial(nome, 92), BorderLayout.NORTH);

        JLabel lblNome = new JLabel(nome);
        lblNome.setFont(EstiloLilas.fonte(Font.BOLD, 22));
        lblNome.setForeground(EstiloLilas.ROXO_ESCURO);

        JLabel lblCargo = EstiloLilas.textoSecundario("Cargo: " + cargo, 13);
        JLabel lblCidade = EstiloLilas.textoSecundario("Cidade: " + cidade, 13);
        JLabel lblEmail = EstiloLilas.textoSecundario("E-mail: " + email, 13);
        JLabel lblTelefone = EstiloLilas.textoSecundario("Telefone: " + telefone, 13);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        for (JComponent c : new JComponent[]{lblNome, lblCargo, lblCidade, lblEmail, lblTelefone}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            info.add(c);
            info.add(Box.createVerticalStrut(4));
        }

        JButton btnEditar = EstiloLilas.botaoPrimario("Editar perfil");
        btnEditar.addActionListener(e -> home.abrirEditarPerfil());

        JButton btnPublicar = EstiloLilas.botaoSecundario("Publicar comunicado");
        btnPublicar.addActionListener(e -> home.abrirComunicados());

        JPanel botoes = new JPanel(new GridLayout(2, 1, 0, 8));
        botoes.setOpaque(false);
        botoes.add(btnEditar);
        botoes.add(btnPublicar);

        JPanel direita = new JPanel(new BorderLayout());
        direita.setOpaque(false);
        direita.add(botoes, BorderLayout.NORTH);

        card.add(esquerda, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(direita, BorderLayout.EAST);

        return card;
    }

    private JPanel montarNumeros() {
        JPanel grade = EstiloLilas.grade(2, 16);

        lblTotal = new JLabel("0", SwingConstants.CENTER);
        lblUltimo = new JLabel("—", SwingConstants.CENTER);

        grade.add(criarCardNumero(lblTotal, "Comunicados enviados"));
        grade.add(criarCardNumero(lblUltimo, "Último comunicado"));

        return grade;
    }

    private JPanel criarCardNumero(JLabel numero, String legenda) {
        JPanel card = EstiloLilas.card(12);
        card.setLayout(new GridLayout(2, 1, 0, 2));

        numero.setFont(EstiloLilas.fonte(Font.BOLD, 24));
        numero.setForeground(EstiloLilas.ROXO);

        JLabel lblLegenda = new JLabel(legenda, SwingConstants.CENTER);
        lblLegenda.setFont(EstiloLilas.fonte(Font.BOLD, 12));
        lblLegenda.setForeground(EstiloLilas.ROXO_ESCURO);

        card.add(numero);
        card.add(lblLegenda);
        return card;
    }

    private void carregarComunicados() {
        listaComunicados.removeAll();

        List<Comunicado> lista = comunicadoController.listarPorAutor(usuario.getIdPessoa());
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        lblTotal.setText(String.valueOf(lista.size()));
        lblUltimo.setText(lista.isEmpty() ? "—" : lista.get(0).getDataPublicacao().format(formato));

        if (lista.isEmpty()) {
            listaComunicados.add(EstiloLilas.vazio("Você ainda não enviou nenhum comunicado."));
        }

        for (Comunicado c : lista) {
            listaComunicados.add(criarCardComunicado(c));
            listaComunicados.add(Box.createVerticalStrut(10));
        }

        listaComunicados.revalidate();
        listaComunicados.repaint();
    }

    private JPanel criarCardComunicado(Comunicado c) {
        JPanel card = EstiloLilas.card(14);
        card.setLayout(new BorderLayout(0, 8));

        String data = c.getDataPublicacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        JLabel lblTitulo = new JLabel(c.getTitulo());
        lblTitulo.setFont(EstiloLilas.fonte(Font.BOLD, 16));
        lblTitulo.setForeground(EstiloLilas.ROXO_ESCURO);

        JLabel lblData = EstiloLilas.textoSecundario(data, 12);

        JPanel titulos = new JPanel();
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        titulos.setOpaque(false);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblData.setAlignmentX(Component.LEFT_ALIGNMENT);
        titulos.add(lblTitulo);
        titulos.add(lblData);

        JLabel status = criarPilulaStatus(c.getStatus());
        JButton btnExcluir = EstiloLilas.botaoPerigo("Excluir");
        btnExcluir.addActionListener(e -> excluir(c));

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        direita.setOpaque(false);
        direita.add(status);
        direita.add(btnExcluir);

        JPanel topo = new JPanel(new BorderLayout(12, 0));
        topo.setOpaque(false);
        topo.add(titulos, BorderLayout.CENTER);
        topo.add(direita, BorderLayout.EAST);

        card.add(topo, BorderLayout.NORTH);
        card.add(EstiloLilas.textoLeitura(c.getConteudo(), 14), BorderLayout.CENTER);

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

    private void excluir(Comunicado c) {
        int op = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir este comunicado?",
                "Excluir comunicado", JOptionPane.YES_NO_OPTION);

        if (op != JOptionPane.YES_OPTION) {
            return;
        }

        boolean ok = comunicadoController.excluirComunicado(c.getId(), usuario.getIdPessoa(), usuario.getTipo());

        if (ok) {
            carregarComunicados();
        } else {
            JOptionPane.showMessageDialog(this, "Não foi possível excluir o comunicado.");
        }
    }
}
