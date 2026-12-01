package view.Componentes;

import view.Componentes.Tema;

import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JToggleButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Insets;

public final class Botoes {

    private Botoes() { }

    public static JButton primario(String texto, Icon icone) {
        JButton b = new JButton(texto, icone);
        b.setBackground(Tema.ACENTO);
        b.setForeground(Tema.BRANCO);
        base(b);
        b.putClientProperty("FlatLaf.style",
                "arc: 999; borderWidth: 0; hoverBackground: #C4409C; pressedBackground: #B93C93");
        return b;
    }

    public static JButton contorno(String texto, Color cor) {
        return contorno(texto, cor, null);
    }

    public static JButton contorno(String texto, Color cor, Icon icone) {
        JButton b = new JButton(texto, icone);
        b.setBackground(Tema.BRANCO);
        b.setForeground(cor);
        base(b);
        String hex = String.format("#%06X", cor.getRGB() & 0xFFFFFF);
        b.putClientProperty("FlatLaf.style", "arc: 999; borderWidth: 1; borderColor: " + hex
                + "; focusedBorderColor: " + hex + "; hoverBorderColor: " + hex
                + "; hoverBackground: #F7F3FC; pressedBackground: #EFE6F8");
        return b;
    }

    public static JToggleButton chip(String texto) {
        JToggleButton b = new JToggleButton(texto);
        base(b);
        b.setMargin(new Insets(8, 20, 8, 20));
        Runnable estilo = () -> {
            b.setBackground(b.isSelected() ? Tema.PRIMARIA : Tema.BRANCO);
            b.setForeground(b.isSelected() ? Tema.BRANCO : Tema.PRIMARIA_ESCURA);
        };
        b.addItemListener(e -> estilo.run());
        estilo.run();
        b.putClientProperty("FlatLaf.style", "arc: 999; borderWidth: 0");
        return b;
    }

    private static void base(AbstractButton b) {
        b.setFont(Tema.fonte(Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(9, 20, 9, 20));
        b.setIconTextGap(8);
    }
}