package view.Componentes;

import util.ImagemUtil;

import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;

public final class VisualizadorImagem {

    private VisualizadorImagem() { }

    public static void mostrar(Component pai, BufferedImage imagem) {
        Dimension tela = Toolkit.getDefaultToolkit().getScreenSize();
        BufferedImage ajustada = ImagemUtil.caber(imagem, (int) (tela.width * 0.85), (int) (tela.height * 0.80));
        JDialog janela = new JDialog(SwingUtilities.getWindowAncestor(pai), "Imagem", JDialog.ModalityType.APPLICATION_MODAL);
        janela.add(new JLabel(new ImageIcon(ajustada)));
        janela.pack();
        janela.setLocationRelativeTo(pai);
        janela.setVisible(true);
    }
}
