package view.Aluno;

import controller.ComentarioController;
import model.Comentario;
import model.Relato;
import model.Usuario;
import view.Componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PainelComentarios extends JPanel {

    private final Usuario usuario;
    private final Relato relato;
    private final HomeView homeView;
    private final ComentarioController comentarioController = new ComentarioController();

    private final ListaVertical listaComentarios = new ListaVertical(8);
    private final JTextField campo = new JTextField();
    private final JCheckBox chkAnonimo = new JCheckBox("Comentar anonimamente");

    public PainelComentarios(Usuario usuario, Relato relato, HomeView homeView) {
        this.usuario = usuario;
        this.relato = relato;
        this.homeView = homeView;

        setLayout(new BorderLayout(0, 14));
        setBackground(Tema.FUNDO_APP);
        setBorder(new EmptyBorder(22, 28, 16, 20));

        montarCabecalho();
        montarCentro();
        montarBarraEnvio();
        carregarComentarios();
    }

    private void montarCabecalho() {
        CartaoArredondado cabecalho = new CartaoArredondado(Tema.BRANCO, null, 24, true);
        cabecalho.setPreenchimento(14, 20);
        cabecalho.setLayout(new BorderLayout(0, 10));

        JPanel topo = new JPanel();
        topo.setOpaque(false);
        topo.setLayout(new BoxLayout(topo, BoxLayout.X_AXIS));

        JButton voltar = Botoes.contorno("Voltar", Tema.PRIMARIA_ESCURA, Icones.seta(16, Tema.PRIMARIA_ESCURA));
        voltar.addActionListener(e -> homeView.abrirFeed());

        String autorNome = (relato != null && !relato.isUsuarioAnonimo() && relato.getAutor() != null)
                ? relato.getAutor().getNome() : "Usuária Anônima";
        String dataStr = (relato != null && relato.getData() != null) ? relato.getData().toString() : "";

        JLabel titulo = new JLabel(relato != null && relato.getTitulo() != null ? relato.getTitulo() : "Relato");
        titulo.setFont(Tema.fonte(Font.BOLD, 18));
        titulo.setForeground(Tema.PRIMARIA_ESCURA);

        JLabel info = new JLabel(autorNome + "  ·  " + dataStr);
        info.setFont(Tema.fonte(Font.PLAIN, 13));
        info.setForeground(Tema.TEXTO_SUAVE);

        topo.add(voltar);
        topo.add(Box.createHorizontalStrut(16));
        topo.add(new Pilha(0).adicionar(titulo, 2).adicionar(info, 0));
        topo.add(Box.createHorizontalGlue());

        String cat = (relato != null && relato.getCategoria() != null)
                ? relato.getCategoria().name().replace("_", " ") : "RELATO";
        topo.add(new Selo(cat, Tema.PRIMARIA));

        TextoQuebrado textoRelato = new TextoQuebrado(relato != null ? relato.getDescricao() : "");
        textoRelato.setFont(Tema.fonte(Font.PLAIN, 14));
        textoRelato.setForeground(Tema.TEXTO);

        cabecalho.add(topo, BorderLayout.NORTH);
        cabecalho.add(textoRelato, BorderLayout.CENTER);
        add(cabecalho, BorderLayout.NORTH);
    }

    private void montarCentro() {
        JScrollPane rolagem = new JScrollPane(listaComentarios);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(24);
        add(rolagem, BorderLayout.CENTER);
    }

    private void montarBarraEnvio() {
        chkAnonimo.setOpaque(false);
        chkAnonimo.setFont(Tema.fonte(Font.PLAIN, 12));
        chkAnonimo.setForeground(Tema.TEXTO_SUAVE);

        campo.putClientProperty("JTextField.placeholderText", "Escreva uma mensagem de apoio...");
        campo.setMargin(new Insets(10, 14, 10, 14));
        campo.setFont(Tema.fonte(Font.PLAIN, 14));
        campo.addActionListener(e -> enviarComentario());

        JButton botaoEnviar = Botoes.primario("Enviar", Icones.enviar(16, Tema.BRANCO));
        botaoEnviar.addActionListener(e -> enviarComentario());

        CartaoArredondado barra = new CartaoArredondado(Tema.BRANCO, null, 28, true);
        barra.setPreenchimento(10, 14);
        barra.setLayout(new BorderLayout(10, 6));
        barra.add(chkAnonimo, BorderLayout.NORTH);
        barra.add(campo, BorderLayout.CENTER);
        barra.add(botaoEnviar, BorderLayout.EAST);

        // Gestor institucional só acompanha os relatos, não comenta
        if (!homeView.ehGestor()) {
            add(barra, BorderLayout.SOUTH);
        }
    }

    private void carregarComentarios() {
        try {
            List<Comentario> doBanco = comentarioController.mostrarComentario(relato.getIdRelato());
            List<CartaoArredondado> itens = new ArrayList<>();
            if (doBanco != null) {
                for (Comentario c : doBanco) {
                    itens.add(criarCartaoComentario(c));
                }
            }
            listaComentarios.setItens(itens, "Nenhum comentário ainda. Deixe a primeira mensagem de apoio!");
        } catch (Exception e) {
            listaComentarios.setItens(new ArrayList<>(), "Erro ao carregar comentários: " + e.getMessage());
        }
    }

    private CartaoArredondado criarCartaoComentario(Comentario c) {
        CartaoArredondado card = new CartaoArredondado(Tema.BRANCO, null, 20, true);
        card.setPreenchimento(14, 18);
        card.setLayout(new BorderLayout(14, 0));

        String nome = (c.isAnonimo() || c.getAutor() == null) ? "Usuária Anônima" : c.getAutor().getNome();
        Color[] par = Tema.parMedalha(nome);

        JPanel esq = new JPanel(new BorderLayout());
        esq.setOpaque(false);
        esq.add(new Medalha(40, par[0], par[1], Icones::balao, null), BorderLayout.NORTH);

        JLabel header = new JLabel(nome + "  ·  " + (c.getData() != null ? c.getData() : ""));
        header.setFont(Tema.fonte(Font.BOLD, 13));
        header.setForeground(Tema.PRIMARIA_ESCURA);

        TextoQuebrado texto = new TextoQuebrado(c.getTexto());
        texto.setFont(Tema.fonte(Font.PLAIN, 14));
        texto.setForeground(Tema.TEXTO);

        card.add(esq, BorderLayout.WEST);
        card.add(new Pilha(0).adicionar(header, 4).adicionar(texto, 0), BorderLayout.CENTER);
        return card;
    }

    private void enviarComentario() {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) return;

        try {
            comentarioController.adicionarComentario(texto, chkAnonimo.isSelected(), usuario.getIdPessoa(), relato.getIdRelato());
            campo.setText("");
            carregarComentarios();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao enviar comentário: " + e.getMessage());
        }
    }
}