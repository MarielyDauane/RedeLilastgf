package view.Componentes;

import javax.swing.JPanel;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class Pilha extends JPanel {

    private final int espaco;
    private int linha;

    public Pilha(int espaco) {
        super(new GridBagLayout());
        this.espaco = espaco;
        setOpaque(false);
    }

    public Pilha adicionar(Component c) {
        return adicionar(c, espaco);
    }

    public Pilha adicionar(Component c, int espacoAbaixo) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = linha++;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(0, 0, espacoAbaixo, 0);
        add(c, g);
        return this;
    }
}
