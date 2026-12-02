package view.Componentes;

import view.Componentes.Tema;

import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public class ListaVertical extends PainelRolavel {

    private final int espaco;

    public ListaVertical() {
        this(0);
    }

    public ListaVertical(int espaco) {
        super(new GridBagLayout());
        this.espaco = espaco;
        setOpaque(false);
        setBorder(new EmptyBorder(2, 0, 12, 4));
    }

    public void setItens(List<? extends JComponent> itens, String mensagemVazia) {
        removeAll();
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTH;
        g.insets = new Insets(0, 0, espaco, 0);
        if (itens.isEmpty()) {
            JLabel vazio = new JLabel(mensagemVazia, SwingConstants.CENTER);
            vazio.setForeground(Tema.TEXTO_SUAVE);
            vazio.setBorder(new EmptyBorder(48, 0, 0, 0));
            g.gridy = 0;
            add(vazio, g);
        } else {
            for (int i = 0; i < itens.size(); i++) {
                g.gridy = i;
                add(itens.get(i), g);
            }
        }
        GridBagConstraints folga = new GridBagConstraints();
        folga.gridx = 0;
        folga.gridy = itens.size() + 1;
        folga.weighty = 1;
        folga.fill = GridBagConstraints.BOTH;
        add(Box.createGlue(), folga);
        revalidate();
        repaint();
    }
}
