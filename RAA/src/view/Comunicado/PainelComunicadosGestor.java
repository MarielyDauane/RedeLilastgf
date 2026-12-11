package view.Comunicado;

import model.Usuario;
import view.Voluntario.EstiloLilas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Área de Comunicados do gestor institucional, com três abas:
 * publicar (com o status dos enviados logo abaixo), todos os comunicados
 * publicados e apenas os comunicados dele.
 */
public class PainelComunicadosGestor extends JPanel {

    private final Usuario usuario;
    private final JPanel area = new JPanel(new BorderLayout());

    private final JButton chipPublicar = EstiloLilas.chip("Publicar", true);
    private final JButton chipTodos = EstiloLilas.chip("Todos os comunicados", false);
    private final JButton chipMeus = EstiloLilas.chip("Meus comunicados", false);

    public PainelComunicadosGestor(Usuario usuario) {
        this.usuario = usuario;

        setLayout(new BorderLayout());
        setBackground(EstiloLilas.FUNDO);

        JPanel abas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        abas.setOpaque(false);
        abas.setBorder(new EmptyBorder(22, 18, 0, 28));
        abas.add(chipPublicar);
        abas.add(chipTodos);
        abas.add(chipMeus);

        area.setOpaque(false);

        add(abas, BorderLayout.NORTH);
        add(area, BorderLayout.CENTER);

        chipPublicar.addActionListener(e -> abrirPublicar());
        chipTodos.addActionListener(e -> abrirTodos());
        chipMeus.addActionListener(e -> abrirMeus());

        abrirPublicar();
    }

    private void abrirPublicar() {
        // Depois de enviar (ou cancelar) volta para esta aba com o formulário limpo e o status atualizado
        trocar(new PainelPublicarComunicado(usuario, this::abrirPublicar,
                PainelMeusComunicados.secaoStatus(usuario, 5)), chipPublicar);
    }

    private void abrirTodos() {
        trocar(new PainelFeedComunicados(), chipTodos);
    }

    private void abrirMeus() {
        trocar(new PainelMeusComunicados(usuario), chipMeus);
    }

    private void trocar(JPanel painel, JButton ativo) {
        area.removeAll();
        area.add(painel, BorderLayout.CENTER);
        area.revalidate();
        area.repaint();

        EstiloLilas.marcarChip(chipPublicar, ativo == chipPublicar);
        EstiloLilas.marcarChip(chipTodos, ativo == chipTodos);
        EstiloLilas.marcarChip(chipMeus, ativo == chipMeus);
    }
}
