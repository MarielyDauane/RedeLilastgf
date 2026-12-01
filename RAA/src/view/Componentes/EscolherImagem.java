package view.Componentes;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;

public final class EscolherImagem {

    private static File ultimaPasta;

    private EscolherImagem() { }

    public static File escolher(Component pai) {
        JFileChooser chooser = new JFileChooser(ultimaPasta);
        chooser.setDialogTitle("Escolher imagem");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter("Imagens (JPG, PNG, GIF, BMP)",
                "jpg", "jpeg", "png", "gif", "bmp"));
        if (chooser.showOpenDialog(pai) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File arquivo = chooser.getSelectedFile();
        ultimaPasta = arquivo.getParentFile();
        return arquivo;
    }
}
