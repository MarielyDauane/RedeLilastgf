package view.Comunicado;

import com.formdev.flatlaf.FlatClientProperties;
import controller.ComunicadoController;
import model.Usuario;
import view.Voluntario.HomeVoluntarioView;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PainelPublicarComunicado extends JPanel {

    private static final Color COR_FUNDO = new Color(248, 243, 252);
    private static final Color COR_PRIMARIA = new Color(124, 58, 237);
    private static final Color COR_TEXTO_TITULO = new Color(59, 13, 96);

    private final Usuario usuario;
    private final HomeVoluntarioView home;
    private final ComunicadoController controller = new ComunicadoController();

    private JTextField txtTitulo;
    private JTextArea txtDescricao;

    public PainelPublicarComunicado(Usuario usuario, HomeVoluntarioView home) {
        this.usuario = usuario;
        this.home = home;

        setLayout(new GridBagLayout());
        setBackground(COR_FUNDO);
        setBorder(new EmptyBorder(24, 32, 24, 32));

        montarCard();
    }

    private void montarCard() {
        JPanel card = new JPanel(new BorderLayout(0, 18));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(28, 34, 28, 34));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 24;");

        JLabel titulo = new JLabel("Novo comunicado");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(COR_TEXTO_TITULO);
        card.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtTitulo = new JTextField();
        txtTitulo.setPreferredSize(new Dimension(0, 38));
        txtTitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtTitulo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Título do comunicado");
        txtTitulo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 14; background: #FAF7FD; borderColor: #E2D4F0; focusedBorderColor: #7C3AED; margin: 0,10,0,10;");

        txtDescricao = new JTextArea(10, 20);
        txtDescricao.setLineWrap(true);
        txtDescricao.setWrapStyleWord(true);
        txtDescricao.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDescricao.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane scrollDescricao = new JScrollPane(txtDescricao);
        scrollDescricao.putClientProperty(FlatClientProperties.STYLE, "arc: 14;");

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(criarLabel("Título"), gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(txtTitulo, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(criarLabel("Descrição"), gbc);
        gbc.gridy = 3;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(scrollDescricao, gbc);

        card.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);

        JButton btnVoltar = new JButton("Voltar");
        btnVoltar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnVoltar.setBackground(new Color(240, 235, 248));
        btnVoltar.setForeground(COR_TEXTO_TITULO);
        btnVoltar.setPreferredSize(new Dimension(115, 40));
        btnVoltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVoltar.putClientProperty(FlatClientProperties.STYLE, "arc: 18; borderWidth: 0; focusWidth: 0;");
        btnVoltar.addActionListener(e -> home.abrirPerfil());

        JButton btnPublicar = new JButton("Publicar");
        btnPublicar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnPublicar.setBackground(COR_PRIMARIA);
        btnPublicar.setForeground(Color.WHITE);
        btnPublicar.setPreferredSize(new Dimension(130, 40));
        btnPublicar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPublicar.putClientProperty(FlatClientProperties.STYLE, "arc: 18; borderWidth: 0; focusWidth: 0;");
        btnPublicar.addActionListener(e -> publicar());

        botoes.add(btnVoltar);
        botoes.add(btnPublicar);
        card.add(botoes, BorderLayout.SOUTH);

        GridBagConstraints gbcMain = new GridBagConstraints();
        gbcMain.fill = GridBagConstraints.BOTH;
        gbcMain.weightx = 1;
        gbcMain.weighty = 1;
        add(card, gbcMain);
    }

    private void publicar() {
        String titulo = txtTitulo.getText().trim();
        String descricao = txtDescricao.getText().trim();

        if (titulo.isEmpty() || descricao.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha o título e a descrição.");
            return;
        }

        boolean ok = controller.publicarComunicado(usuario.getIdPessoa(), titulo, descricao);

        if (ok) {
            JOptionPane.showMessageDialog(this, controller.getMensagemSucesso());
            home.abrirPerfil();
            JOptionPane.showMessageDialog(this, "Não foi possível publicar o comunicado.");
        }
    }

    private JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(COR_TEXTO_TITULO);
        return lbl;
    }
}

