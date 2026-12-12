package view.Aluno;

import com.formdev.flatlaf.FlatClientProperties;
import controller.RelatoController;
import model.Usuario;
import view.Componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PainelPublicarRelato extends JPanel {
    private final Usuario usuario;
    private final HomeView homeView;
    private final RelatoController relatoController = new RelatoController();

    private JTextField txtTitulo;
    private JTextField txtLocal;
    private JComboBox<String> cbCategoria;
    private JTextArea txtRelato;
    private JCheckBox chkAnonimo;

    public PainelPublicarRelato(Usuario usuario, HomeView homeView) {
        this.usuario = usuario;
        this.homeView = homeView;

        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO_APP);

        montarPagina();
    }

    private void montarPagina() {
        Pilha pagina = new Pilha(0);
        pagina.adicionar(LogoRedeLilas.criarBannerHorizontal(
                "Publicar relato",
                "Compartilhe sua experiência com segurança. Você pode publicar de forma anônima.",
                Icones.mais(24, Color.WHITE)
        ), 10);

        CartaoArredondado cartao = new CartaoArredondado(Tema.BRANCO, null, 22, true);
        cartao.setPreenchimento(20, 26);
        cartao.setLayout(new BorderLayout());

        txtTitulo = new JTextField();
        txtTitulo.putClientProperty("JTextField.placeholderText", "Ex.: Situação no bloco de aulas");
        txtTitulo.setMargin(new Insets(8, 12, 8, 12));

        txtLocal = new JTextField();
        txtLocal.putClientProperty("JTextField.placeholderText", "Ex.: Campus II - Folha 17");
        txtLocal.setMargin(new Insets(8, 12, 8, 12));

        JPanel linhaDupla = new JPanel(new GridLayout(1, 2, 16, 0));
        linhaDupla.setOpaque(false);
        linhaDupla.add(new Pilha(0).adicionar(rotulo("Título do relato"), 4).adicionar(txtTitulo, 0));
        linhaDupla.add(new Pilha(0).adicionar(rotulo("Local / Campus"), 4).adicionar(txtLocal, 0));

        cbCategoria = new JComboBox<>(new String[]{
                "ASSÉDIO MORAL",
                "ASSÉDIO SEXUAL",
                "DISCRIMINAÇÃO",
                "OPRESSÃO",
                "OUTRO"
        });
        cbCategoria.setPreferredSize(new Dimension(0, 38));
        cbCategoria.setFont(Tema.fonte(Font.PLAIN, 14));
        cbCategoria.putClientProperty(FlatClientProperties.STYLE, "arc: 12;");

        txtRelato = new JTextArea(6, 20);
        txtRelato.setLineWrap(true);
        txtRelato.setWrapStyleWord(true);
        txtRelato.setMargin(new Insets(10, 12, 10, 12));
        txtRelato.setFont(Tema.fonte(Font.PLAIN, 14));
        txtRelato.putClientProperty("JTextArea.placeholderText", "Escreva seu relato aqui...");
        JScrollPane rolagemTexto = new JScrollPane(txtRelato);
        rolagemTexto.setBorder(BorderFactory.createLineBorder(Tema.BORDA));

        chkAnonimo = new JCheckBox("Publicar anonimamente");
        chkAnonimo.setOpaque(false);
        chkAnonimo.setFont(Tema.fonte(Font.BOLD, 13));
        chkAnonimo.setForeground(Tema.PRIMARIA_ESCURA);

        JLabel aviso = new JLabel("Seu relato passará por análise antes de ser exibido publicamente no feed.");
        aviso.setFont(Tema.fonte(Font.PLAIN, 13));
        aviso.setForeground(Tema.TEXTO_SUAVE);

        JButton btnCancelar = Botoes.contorno("Cancelar", Tema.PRIMARIA_ESCURA);
        btnCancelar.addActionListener(e -> homeView.abrirFeed());

        JButton btnPublicar = Botoes.primario("Publicar relato", Icones.check(16, Tema.BRANCO));
        btnPublicar.addActionListener(e -> publicar());

        JPanel linhaBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        linhaBotoes.setOpaque(false);
        linhaBotoes.add(btnCancelar);
        linhaBotoes.add(btnPublicar);

        Pilha campos = new Pilha(6);
        campos.adicionar(linhaDupla, 12);
        campos.adicionar(rotulo("Categoria"), 4);
        campos.adicionar(cbCategoria, 12);
        campos.adicionar(rotulo("Seu relato"), 4);
        campos.adicionar(rolagemTexto, 10);
        campos.adicionar(chkAnonimo, 8);
        campos.adicionar(aviso, 12);
        campos.adicionar(linhaBotoes, 0);

        cartao.add(campos, BorderLayout.CENTER);
        pagina.adicionar(cartao, 0);

        PainelRolavel corpo = new PainelRolavel(new BorderLayout());
        corpo.setOpaque(false);
        corpo.setBorder(new EmptyBorder(22, 28, 16, 20));
        corpo.add(pagina, BorderLayout.NORTH);

        JScrollPane rolagem = new JScrollPane(corpo);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(28);

        add(rolagem, BorderLayout.CENTER);
    }

    private JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fonte(Font.BOLD, 14));
        l.setForeground(Tema.PRIMARIA_ESCURA);
        return l;
    }

    private void publicar() {
        if (usuario == null || usuario.getIdPessoa() <= 0) {
            JOptionPane.showMessageDialog(this, "Usuário não autenticado no banco.");
            return;
        }

        String titulo = txtTitulo.getText().trim();
        String local = txtLocal.getText().trim();
        String descricao = txtRelato.getText().trim();

        if (titulo.isEmpty() || descricao.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha o título e o texto do relato.");
            return;
        }

        if (local.isEmpty()) {
            local = "UNIFESSPA - Marabá";
        }

        String categoriaEnum = cbCategoria.getSelectedItem().toString()
                .replace("ASSÉDIO", "ASSEDIO")
                .replace("DISCRIMINAÇÃO", "DISCRIMINACAO")
                .replace("OPRESSÃO", "OPRESSAO")
                .replace(" ", "_");

        try {
            relatoController.criarRelato(
                    titulo,
                    descricao,
                    local,
                    chkAnonimo.isSelected(),
                    categoriaEnum,
                    usuario.getIdPessoa()
            );
            JOptionPane.showMessageDialog(this, "Relato enviado com sucesso!");
            homeView.abrirFeed();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erro ao salvar relato no banco: " + e.getMessage());
        }
    }
}
