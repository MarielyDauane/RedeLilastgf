package view.Adm;

import controller.AdministradorController;
import model.RelatoModeracao;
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
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Font;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** RFA06 - feed de relatos publicados, como a comunidade vê, com exclusão (RFA02). */
class PainelFeedAdmin extends JPanel implements JanelaAdministrador.Pagina {

    private static final int LIMITE_PREVIA = 320;

    private final AdministradorController controller;
    private final JanelaAdministrador janela;

    private List<RelatoModeracao> todos = new ArrayList<>();
    private final ListaVertical lista = new ListaVertical(14);
    private final JTextField busca = ComponentesAdm.campoBusca("Buscar no feed");
    private final JLabel contagem = ComponentesAdm.texto("", Font.BOLD, 14, Tema.TEXTO);

    PainelFeedAdmin(AdministradorController controller, JanelaAdministrador janela) {
        super(new BorderLayout(0, 16));
        this.controller = controller;
        this.janela = janela;
        setOpaque(false);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(contagem, BorderLayout.WEST);
        barra.add(busca, BorderLayout.EAST);
        busca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }
        });

        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setBorder(null);
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(18);

        // Coluna central com largura de leitura confortável
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.setBorder(new EmptyBorder(0, 0, 0, 0));
        centro.add(rolagem, BorderLayout.CENTER);

        add(barra, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        recarregar();
    }

    @Override
    public void recarregar() {
        Tarefa.executar(controller::listarFeed, l -> {
            todos = l;
            filtrar();
        }, e -> Mensagens.erro(this, e));
    }

    private void filtrar() {
        String termo = normalizar(busca.getText());
        List<JComponent> cartoes = new ArrayList<>();
        for (RelatoModeracao r : todos) {
            if (termo.isEmpty() || normalizar(r.getTitulo() + " " + r.getDescricao() + " " + r.getLocal()).contains(termo)) {
                cartoes.add(cartao(r));
            }
        }
        contagem.setText(cartoes.size() + (cartoes.size() == 1 ? " relato publicado" : " relatos publicados"));
        lista.setItens(cartoes, termo.isEmpty() ? "Ainda não há relatos publicados." : "Nenhum relato encontrado.");
    }

    private JComponent cartao(RelatoModeracao r) {
        CartaoArredondado c = new CartaoArredondado(Tema.BRANCO, Tema.BORDA, 18);
        c.setPreenchimento(18, 22);
        c.setLayout(new BorderLayout(0, 12));

        // Cabeçalho: autora (respeitando anonimato) + categoria
        JPanel topo = new JPanel(new BorderLayout(12, 0));
        topo.setOpaque(false);
        JComponent avatar = r.isAnonimo()
                ? new ComponentesAdm.IconeCircular(view.Componentes.Icones.usuario(18, Tema.PRIMARIA), Tema.PRIMARIA, 38)
                : new ComponentesAdm.Avatar(r.getNomeAutora(), 38);
        topo.add(avatar, BorderLayout.WEST);
        JPanel quem = new JPanel();
        quem.setOpaque(false);
        quem.setLayout(new BoxLayout(quem, BoxLayout.Y_AXIS));
        quem.add(ComponentesAdm.texto(r.getAutoraPublica(), Font.BOLD, 14, Tema.TEXTO));
        quem.add(ComponentesAdm.texto(r.getLocal() + "  ·  " + ComponentesAdm.tempoRelativo(r.getDataEnvio()),
                Font.PLAIN, 12, Tema.TEXTO_SUAVE));
        topo.add(quem, BorderLayout.CENTER);
        JPanel direita = new JPanel(new BorderLayout());
        direita.setOpaque(false);
        direita.add(ComponentesAdm.pilula(ComponentesAdm.rotulo(r.getCategoria()), ComponentesAdm.cor(r.getCategoria())),
                BorderLayout.NORTH);
        topo.add(direita, BorderLayout.EAST);

        // Conteúdo
        JPanel corpo = new JPanel();
        corpo.setOpaque(false);
        corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
        TextoQuebrado titulo = new TextoQuebrado(r.getTitulo());
        titulo.setFont(Tema.fonte(Font.BOLD, 16));
        titulo.setForeground(Tema.TEXTO);
        String previa = r.getDescricao().length() > LIMITE_PREVIA
                ? r.getDescricao().substring(0, LIMITE_PREVIA).trim() + "…"
                : r.getDescricao();
        TextoQuebrado texto = new TextoQuebrado(previa);
        texto.setFont(Tema.fonte(Font.PLAIN, 14));
        texto.setForeground(Tema.TEXTO);
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        texto.setAlignmentX(LEFT_ALIGNMENT);
        corpo.add(titulo);
        corpo.add(Box.createVerticalStrut(6));
        corpo.add(texto);

        // Rodapé: quem moderou + excluir
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.setBorder(new EmptyBorder(4, 0, 0, 0));
        String moderacao = r.getNomeModeradora() == null ? "" :
                "Aprovado por " + r.getNomeModeradora() + " em " + ComponentesAdm.dataHora(r.getDataModeracao());
        rodape.add(ComponentesAdm.texto(moderacao, Font.PLAIN, 12, Tema.TEXTO_SUAVE), BorderLayout.WEST);
        JButton excluir = Botoes.contorno("Excluir", ComponentesAdm.VERMELHO, IconesAdm.lixeira(14, ComponentesAdm.VERMELHO));
        excluir.setFont(Tema.fonte(Font.BOLD, 12));
        excluir.setMargin(new java.awt.Insets(5, 14, 5, 14));
        excluir.addActionListener(e -> excluir(r));
        rodape.add(excluir, BorderLayout.EAST);

        c.add(topo, BorderLayout.NORTH);
        c.add(corpo, BorderLayout.CENTER);
        c.add(rodape, BorderLayout.SOUTH);
        return c;
    }

    private void excluir(RelatoModeracao r) {
        int resp = JOptionPane.showConfirmDialog(this,
                "Remover do feed e excluir permanentemente o relato \"" + r.getTitulo() + "\"?\n"
                        + "Os comentários dele também serão apagados.",
                "Excluir relato", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resp != JOptionPane.YES_OPTION) return;
        Tarefa.executar(() -> {
            controller.excluirRelato(r);
            return true;
        }, ok -> {
            Mensagens.info(this, "Relato excluído.");
            recarregar();
            janela.atualizarContadores();
        }, e -> Mensagens.erro(this, e));
    }

    private static String normalizar(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }
}
