package view.Componentes;

import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.text.DefaultCaret;
import java.awt.Dimension;
import java.awt.Rectangle;


public class TextoQuebrado extends JTextArea {

    private int ultimaLargura = -1;

    public TextoQuebrado(String texto) {
        super();
        ((DefaultCaret) getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
        setText(texto == null ? "" : texto);
        setEditable(false);
        setLineWrap(true);
        setWrapStyleWord(true);
        setOpaque(false);
        setBorder(null);
    }


    @Override
    public void scrollRectToVisible(Rectangle area) {
    }

    @Override
    public void setBounds(int x, int y, int w, int h) {
        super.setBounds(x, y, w, h);
        if (w != ultimaLargura) {
            ultimaLargura = w;
            SwingUtilities.invokeLater(() -> {
                revalidate();
                repaint();
            });
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(100, super.getPreferredSize().height);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(40, getPreferredSize().height);
    }
}
