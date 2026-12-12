package view.Adm;

import controller.AdministradorController;
import model.Comunicado;
import util.Mensagens;
import util.Tarefa;
import view.Componentes.CartaoArredondado;
import view.Componentes.ListaVertical;
import view.Componentes.Tema;
import view.Componentes.TextoQuebrado;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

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
        Tarefa.executar(controller::listarComunicadosPublicados, this::mostrar, e -> Mensagens.erro(this, e));
    }

    private void mostrar(List<Comunicado> publicados) {
        List<JComponent> cartoes = new ArrayList<>();
        for (Comunicado c : publicados) {
            cartoes.add(criarCartao(c));
        }
        lista.setItens(cartoes, "Nenhum comunicado publicado.");
    }

    private JComponent criarCartao(Comunicado c) {
        CartaoArredondado cartao = ComponentesAdm.cartao();
        cartao.setPreenchimento(18, 22);
        cartao.setLayout(new BorderLayout(16, 0));

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.setOpaque(false);
        esquerda.add(new ComponentesAdm.Avatar(c.getAutor().getNome(), 48), BorderLayout.NORTH);

        JLabel titulo = ComponentesAdm.texto(c.getTitulo(), Font.BOLD, 17, Tema.TEXTO);
        JLabel meta = ComponentesAdm.texto("Publicado por " + c.getAutor().getNome()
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

        cartao.add(esquerda, BorderLayout.WEST);
        cartao.add(centro, BorderLayout.CENTER);
        return cartao;
    }

    private String textoDoTipo(String tipo) {
        if ("GESTOR_INSTITUCIONAL".equalsIgnoreCase(tipo)) return "gestão institucional";
        if ("VOLUNTARIO".equalsIgnoreCase(tipo)) return "voluntária";
        if ("ADMINISTRADOR".equalsIgnoreCase(tipo)) return "administração";
        return "usuária";
    }
}
