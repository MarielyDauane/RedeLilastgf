package view.Adm;

import controller.AdministradorController;
import model.PerfilAdministrador;
import model.RelatoModeracao;
import model.StatusRelato;
import util.Mensagens;
import util.Tarefa;
import view.Voluntario.EstiloLilas;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

/**
 * "Meu perfil" da administradora: dados de cadastro, números da atuação
 * e as últimas moderações. Mesmo visual do perfil do gestor e da voluntária.
 */
class PainelPerfilAdmin extends JPanel implements JanelaAdministrador.Pagina {

    private record Dados(PerfilAdministrador perfil, List<RelatoModeracao> moderacoes) { }

    private final AdministradorController controller;
    private final JanelaAdministrador janela;
    private final EstiloLilas.ListaVertical conteudo = EstiloLilas.listaVertical();

    PainelPerfilAdmin(AdministradorController controller, JanelaAdministrador janela) {
        super(new BorderLayout());
        this.controller = controller;
        this.janela = janela;
        setOpaque(false);
        add(EstiloLilas.rolagem(conteudo), BorderLayout.CENTER);
        conteudo.add(EstiloLilas.vazio("Carregando…"));
        recarregar();
    }

    @Override
    public void recarregar() {
        Tarefa.executar(() -> new Dados(controller.carregarMeuPerfil(), controller.listarMinhasModeracoes()),
                this::montar, e -> Mensagens.erro(this, e));
    }

    private void montar(Dados d) {
        conteudo.removeAll();
        PerfilAdministrador p = d.perfil();
        String nome = p != null ? p.getNome() : controller.getLogada().getNome();

        conteudo.add(EstiloLilas.banner("Olá, " + primeiroNome(nome) + "!",
                "Seus dados e sua atuação na moderação da Rede Lilás.", EstiloLilas.ICONE_PESSOA));
        conteudo.add(Box.createVerticalStrut(10));
        conteudo.add(montarCardPerfil(p, nome));
        conteudo.add(Box.createVerticalStrut(14));
        conteudo.add(montarNumeros(p));
        conteudo.add(Box.createVerticalStrut(18));
        conteudo.add(EstiloLilas.tituloSecao("Minhas últimas moderações"));
        conteudo.add(Box.createVerticalStrut(10));

        if (d.moderacoes().isEmpty()) {
            conteudo.add(EstiloLilas.vazio("Você ainda não aprovou nem rejeitou nenhum relato."));
        }
        for (RelatoModeracao r : d.moderacoes()) {
            conteudo.add(cardModeracao(r));
            conteudo.add(Box.createVerticalStrut(10));
        }
        conteudo.revalidate();
        conteudo.repaint();
    }

    private JPanel montarCardPerfil(PerfilAdministrador p, String nome) {
        JPanel card = EstiloLilas.card(18);
        card.setLayout(new BorderLayout(22, 0));

        String email = p != null ? p.getEmail() : controller.getLogada().getEmail();
        String telefone = p != null ? valor(p.getTelefone()) : "Não informado";
        String bio = p != null ? p.getBio() : null;

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.setOpaque(false);
        esquerda.add(EstiloLilas.avatarInicial(nome, 92), BorderLayout.NORTH);

        JLabel lblNome = new JLabel(nome);
        lblNome.setFont(EstiloLilas.fonte(Font.BOLD, 22));
        lblNome.setForeground(EstiloLilas.ROXO_ESCURO);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        JComponent[] linhas = {
                lblNome,
                EstiloLilas.textoSecundario("Função: Administração da rede", 13),
                EstiloLilas.textoSecundario("E-mail: " + email, 13),
                EstiloLilas.textoSecundario("Telefone: " + telefone, 13)
        };
        for (JComponent c : linhas) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            info.add(c);
            info.add(Box.createVerticalStrut(4));
        }
        if (bio != null && !bio.isBlank()) {
            info.add(Box.createVerticalStrut(6));
            JComponent textoBio = EstiloLilas.textoLeitura(bio, 13);
            textoBio.setAlignmentX(Component.LEFT_ALIGNMENT);
            info.add(textoBio);
        }

        JButton btnEditar = EstiloLilas.botaoPrimario("Editar perfil");
        btnEditar.addActionListener(e -> janela.abrirEditarPerfil());

        JButton btnModerar = EstiloLilas.botaoSecundario("Ir para moderação");
        btnModerar.addActionListener(e -> janela.abrirModeracao());

        JPanel botoes = new JPanel(new GridLayout(2, 1, 0, 8));
        botoes.setOpaque(false);
        botoes.add(btnEditar);
        botoes.add(btnModerar);

        JPanel direita = new JPanel(new BorderLayout());
        direita.setOpaque(false);
        direita.add(botoes, BorderLayout.NORTH);

        card.add(esquerda, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(direita, BorderLayout.EAST);
        return card;
    }

    private JPanel montarNumeros(PerfilAdministrador p) {
        JPanel grade = EstiloLilas.grade(3, 16);
        grade.add(cardNumero(p == null ? "0" : String.valueOf(p.getRelatosModerados()), "Relatos moderados"));
        grade.add(cardNumero(p == null ? "0" : String.valueOf(p.getCadastrosAnalisados()), "Cadastros analisados"));
        grade.add(cardNumero(p == null || p.getUltimaDecisao() == null ? "—"
                : ComponentesAdm.dataCurta(p.getUltimaDecisao()), "Última decisão"));
        return grade;
    }

    private JPanel cardNumero(String valor, String legenda) {
        JPanel card = EstiloLilas.card(12);
        card.setLayout(new GridLayout(2, 1, 0, 2));

        JLabel numero = new JLabel(valor, SwingConstants.CENTER);
        numero.setFont(EstiloLilas.fonte(Font.BOLD, 24));
        numero.setForeground(EstiloLilas.ROXO);

        JLabel lblLegenda = new JLabel(legenda, SwingConstants.CENTER);
        lblLegenda.setFont(EstiloLilas.fonte(Font.BOLD, 12));
        lblLegenda.setForeground(EstiloLilas.ROXO_ESCURO);

        card.add(numero);
        card.add(lblLegenda);
        return card;
    }

    private JPanel cardModeracao(RelatoModeracao r) {
        JPanel card = EstiloLilas.card(14);
        card.setLayout(new BorderLayout(12, 0));

        JLabel titulo = new JLabel(r.getTitulo());
        titulo.setFont(EstiloLilas.fonte(Font.BOLD, 15));
        titulo.setForeground(EstiloLilas.ROXO_ESCURO);

        JLabel meta = EstiloLilas.textoSecundario(ComponentesAdm.rotulo(r.getCategoria())
                + "  ·  decidido em " + ComponentesAdm.dataHora(r.getDataModeracao()), 12);

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(meta);

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        direita.setOpaque(false);
        direita.add(pilulaStatus(r.getStatus()));

        card.add(textos, BorderLayout.CENTER);
        card.add(direita, BorderLayout.EAST);
        return card;
    }

    private static JLabel pilulaStatus(StatusRelato s) {
        if (s == StatusRelato.APROVADO) {
            return EstiloLilas.pilula("APROVADO", new Color(220, 252, 231), new Color(22, 101, 52));
        }
        if (s == StatusRelato.REJEITADO) {
            return EstiloLilas.pilula("REJEITADO", new Color(254, 226, 226), new Color(153, 27, 27));
        }
        return EstiloLilas.pilula("AGUARDANDO", new Color(255, 243, 205), new Color(133, 100, 4));
    }

    private static String valor(String texto) {
        return texto != null && !texto.isBlank() ? texto : "Não informado";
    }

    private static String primeiroNome(String nome) {
        if (nome == null || nome.isBlank()) return "administradora";
        return nome.trim().split("\\s+")[0];
    }
}
