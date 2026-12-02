package util;

import javax.swing.JOptionPane;
import java.awt.Component;

public final class Mensagens {

    private Mensagens() { }

    public static void info(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "Rede Lilás", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void erro(Component pai, Exception e) {
        if (e instanceof IllegalArgumentException) {
            JOptionPane.showMessageDialog(pai, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } else {
            e.printStackTrace();
            JOptionPane.showMessageDialog(pai,
                    "Não foi possível concluir a operação.\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
