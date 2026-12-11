package view.Adm;

import controller.AdministradorController;
import model.Comunicado;
import util.Mensagens;
import util.Tarefa;
import view.Componentes.Botoes;
import view.Componentes.CartaoArredondado;
import view.Componentes.ListaVertical;
import view.Componentes.Tema;
import view.Componentes.TextoQuebrado;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/**
 * Análise dos comunicados enviados por gestores e voluntárias: a administradora
 * aprova (o comunicado passa a aparecer para a rede) ou reprova.
 */
class PainelModeracaoComunicados extends JPanel implements JanelaAdministrador.Pagina {

    private final AdministradorController controller;
    private final ListaVertical lista = new ListaVertical(14);

    PainelModeracaoComunicados(AdministradorController controller, JanelaAdministrador janela) {
        super(new BorderLayout(0, 14));
        this.controller = controller;
        setOpaque(false);

        javax.swing.JScrollPane rolagem = ComponentesAdm.rolagem(lista);
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        add(rolagem, BorderLayout.CENTER);
        recarregar();
    }

    @Override
    public void recarregar() {
        Tarefa.executar(controller::listarComunicadosPendentes, this::mostrar, e -> Mensagens.erro(this, e));
    }

    private void mostrar(List<Comunicado> pendentes) {
        List<JComponent> cartoes = new ArrayList<>();
        for (Comunicado c : pendentes) {
            cartoes.add(criarCartao(c));
        }
        lista.setItens(cartoes, "Nenhum comunicado aguardando aprovação.");
    }

    private JComponent criarCartao(Comunicado c) {
        CartaoArredondado cartao = ComponentesAdm.cartao();
        cartao.setPreenchimento(18, 22);
        cartao.setLayout(new BorderLayout(16, 0));

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.setOpaque(false);
        esquerda.add(new ComponentesAdm.Avatar(c.getAutor().getNome(), 48), BorderLayout.NORTH);

        JLabel titulo = ComponentesAdm.texto(c.getTitulo(), Font.BOLD, 17, Tema.TEXTO);
        JLabel meta = ComponentesAdm.texto("Enviado por " + c.getAutor().getNome()
                + " (" + textoDoTipo(c.getAutor().getTipo()) + ")  ·  "
                + ComponentesAdm.dataHora(c.getDataPublicacao()), Font.PLAIN, 13, Tema.TEXTO_SUAVE);
        TextoQuebrado conteudo = new TextoQuebrado(c.getConteudo());
        conteudo.setFont(Tema.fonte(Font.PLAIN, 14));
        conteudo.setForeground(Tema.TEXTO);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        for (JComponent comp : new JComponent[]{titulo, meta, conteudo}) {
            comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        centro.add(titulo);
        centro.add(Box.createVerticalStrut(2));
        centro.add(meta);
        centro.add(Box.createVerticalStrut(10));
        centro.add(conteudo);

        JButton reprovar = Botoes.contorno("Reprovar", ComponentesAdm.VERMELHO,
                IconesAdm.fechar(15, ComponentesAdm.VERMELHO));
        reprovar.addActionListener(e -> confirmarEExecutar(
                "Reprovar o comunicado \"" + c.getTitulo() + "\"?\nEle não será publicado.",
                "Reprovar comunicado", () -> controller.reprovarComunicado(c), "Comunicado reprovado."));

        JButton aprovar = Botoes.primario("Aprovar", IconesAdm.check(15, Tema.BRANCO));
        aprovar.putClientProperty("FlatLaf.style",
                "arc: 999; borderWidth: 0; background: #2F8A64; hoverBackground: #277555; pressedBackground: #1F5E44");
        aprovar.addActionListener(e -> confirmarEExecutar(
                "Aprovar o comunicado \"" + c.getTitulo() + "\"?\nEle ficará visível para toda a rede.",
                "Aprovar comunicado", () -> controller.aprovarComunicado(c), "Comunicado aprovado."));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(reprovar);
        botoes.add(aprovar);

        JPanel direita = new JPanel(new BorderLayout());
        direita.setOpaque(false);
        direita.add(botoes, BorderLayout.NORTH);

        cartao.add(esquerda, BorderLayout.WEST);
        cartao.add(centro, BorderLayout.CENTER);
        cartao.add(direita, BorderLayout.EAST);
        return cartao;
    }

    private String textoDoTipo(String tipo) {
        if ("GESTOR_INSTITUCIONAL".equalsIgnoreCase(tipo)) return "gestão institucional";
        if ("VOLUNTARIO".equalsIgnoreCase(tipo)) return "voluntária";
        if ("ADMINISTRADOR".equalsIgnoreCase(tipo)) return "administração";
        return "usuária";
    }

    private void confirmarEExecutar(String pergunta, String titulo, Runnable acao, String sucesso) {
        int resp = JOptionPane.showConfirmDialog(this, pergunta, titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (resp != JOptionPane.YES_OPTION) return;
        Tarefa.executar(() -> {
            acao.run();
            return true;
        }, ok -> {
            Mensagens.info(this, sucesso);
            recarregar();
        }, e -> {
            Mensagens.erro(this, e);
            recarregar();
        });
    }
}
