package view.Comunicado;

import controller.ComunicadoController;
import model.Usuario;
import view.Voluntario.EstiloLilas;
import view.Voluntario.HomeVoluntarioView;

import javax.swing.*;
import java.awt.*;

public class PainelPublicarComunicado extends JPanel {

    private final Usuario usuario;
    private final Runnable aoConcluir;
    private final JComponent rodape;
    private final ComunicadoController controller = new ComunicadoController();

    private JTextField txtTitulo;
    private JTextArea txtDescricao;

    public PainelPublicarComunicado(Usuario usuario, HomeVoluntarioView home) {
        this(usuario, home::abrirPerfil);
    }

    public PainelPublicarComunicado(Usuario usuario, Runnable aoConcluir) {
        this(usuario, aoConcluir, null);
    }

    /**
     * aoConcluir roda ao cancelar ou depois de publicar (permite usar o painel em outras telas).
     * rodape (opcional) aparece embaixo do formulário, dentro da mesma rolagem.
     */
    public PainelPublicarComunicado(Usuario usuario, Runnable aoConcluir, JComponent rodape) {
        this.usuario = usuario;
        this.aoConcluir = aoConcluir;
        this.rodape = rodape;

        setLayout(new BorderLayout());
        setOpaque(false);

        EstiloLilas.ListaVertical conteudo = EstiloLilas.listaVertical();
        conteudo.add(EstiloLilas.banner("Publicar comunicado",
                "Compartilhe avisos e informações importantes com a rede.", EstiloLilas.ICONE_MAIS));
        conteudo.add(Box.createVerticalStrut(10));
        conteudo.add(montarCard());
        if (rodape != null) {
            conteudo.add(Box.createVerticalStrut(22));
            conteudo.add(rodape);
        }

        add(EstiloLilas.tela(conteudo), BorderLayout.CENTER);
    }

    private JPanel montarCard() {
        JPanel card = EstiloLilas.card(22);
        card.setLayout(new BorderLayout(0, 16));

        txtTitulo = EstiloLilas.campo("Ex.: Roda de conversa na quinta-feira");
        txtDescricao = new JTextArea(9, 20);
        JScrollPane scrollDescricao = EstiloLilas.areaTexto(txtDescricao);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(EstiloLilas.rotulo("Título"), gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        form.add(txtTitulo, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(EstiloLilas.rotulo("Descrição"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(scrollDescricao, gbc);

        JLabel aviso = EstiloLilas.textoSecundario(
                "Seu comunicado será analisado pela administração antes de ficar visível para a comunidade.", 12);

        JButton btnVoltar = EstiloLilas.botaoSecundario("Cancelar");
        btnVoltar.addActionListener(e -> aoConcluir.run());

        JButton btnPublicar = EstiloLilas.botaoPrimario("Publicar comunicado");
        btnPublicar.addActionListener(e -> publicar());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(btnVoltar);
        botoes.add(btnPublicar);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(aviso, BorderLayout.WEST);
        rodape.add(botoes, BorderLayout.EAST);

        card.add(form, BorderLayout.CENTER);
        card.add(rodape, BorderLayout.SOUTH);
        return card;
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
            aoConcluir.run();   // voluntário: perfil recarrega e mostra o novo comunicado
        } else {
            JOptionPane.showMessageDialog(this, "Não foi possível publicar o comunicado.");
        }
    }
}