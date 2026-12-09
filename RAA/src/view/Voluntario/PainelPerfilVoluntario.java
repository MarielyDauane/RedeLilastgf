package view.Voluntario;

import controller.ComunicadoController;
import controller.VoluntarioController;
import model.Comunicado;
import model.Usuario;
import model.Voluntario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PainelPerfilVoluntario extends JPanel {

    private final Usuario usuario;
    private final HomeVoluntarioView home;
    private final VoluntarioController voluntarioController = new VoluntarioController();
    private final ComunicadoController comunicadoController = new ComunicadoController();

    private EstiloLilas.ListaVertical listaComunicados;
    private JLabel lblTotal;
    private JLabel lblUltimo;

    public PainelPerfilVoluntario(Usuario usuario, HomeVoluntarioView home) {
        this.usuario = usuario;
        this.home = home;

        setLayout(new BorderLayout());
        setOpaque(false);

        Voluntario dados = voluntarioController.mostrarInfos(usuario.getIdPessoa());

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

    private JPanel montarCardPerfil(Voluntario dados) {
        JPanel card = EstiloLilas.card(18);
        card.setLayout(new BorderLayout(22, 0));

        String nome = dados != null ? dados.getNome() : usuario.getNome();
        String email = dados != null ? dados.getEmail() : usuario.getEmail();
        String telefone = dados != null && dados.getContato() != null && !dados.getContato().trim().isEmpty()
                ? dados.getContato() : "Não informado";
        String apresentacao = dados != null && dados.getBiografia() != null && !dados.getBiografia().trim().isEmpty()
                ? dados.getBiografia() : "Nenhuma apresentação ainda. Clique em \"Editar perfil\" para escrever a sua.";

        JComponent avatar = EstiloLilas.avatarInicial(nome, 92);

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.setOpaque(false);
        esquerda.add(avatar, BorderLayout.NORTH);

        JLabel lblNome = new JLabel(nome);
        lblNome.setFont(EstiloLilas.fonte(Font.BOLD, 22));
        lblNome.setForeground(EstiloLilas.ROXO_ESCURO);

        JLabel lblEmail = EstiloLilas.textoSecundario("E-mail: " + email, 13);
        JLabel lblTelefone = EstiloLilas.textoSecundario("Telefone: " + telefone, 13);

        JTextArea txtApresentacao = EstiloLilas.textoLeitura(apresentacao, 13);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        for (JComponent c : new JComponent[]{lblNome, lblEmail, lblTelefone, txtApresentacao}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        info.add(lblNome);
        info.add(Box.createVerticalStrut(4));
        info.add(lblEmail);
        info.add(lblTelefone);
        info.add(Box.createVerticalStrut(10));
        info.add(txtApresentacao);

        JButton btnEditar = EstiloLilas.botaoPrimario("Editar perfil");
        btnEditar.addActionListener(e -> home.abrirEditarPerfil());

        JButton btnPublicar = EstiloLilas.botaoSecundario("Publicar comunicado");
        btnPublicar.addActionListener(e -> home.abrirPublicarComunicado());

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

        grade.add(criarCardNumero(lblTotal, "Comunicados publicados"));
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
            listaComunicados.add(EstiloLilas.vazio("Você ainda não publicou nenhum comunicado."));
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

        JButton btnExcluir = EstiloLilas.botaoPerigo("Excluir");
        btnExcluir.addActionListener(e -> excluir(c));

        JPanel direita = new JPanel(new BorderLayout());
        direita.setOpaque(false);
        direita.add(btnExcluir, BorderLayout.NORTH);

        JPanel topo = new JPanel(new BorderLayout(12, 0));
        topo.setOpaque(false);
        topo.add(titulos, BorderLayout.CENTER);
        topo.add(direita, BorderLayout.EAST);

        card.add(topo, BorderLayout.NORTH);
        card.add(EstiloLilas.textoLeitura(c.getConteudo(), 14), BorderLayout.CENTER);

        return card;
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