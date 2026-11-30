package app;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.Aluno.LoginView;

public class Main {

    public static void main(String[] args) {
        try {
            // 1. Ativa o tema claro moderno do FlatLaf
            FlatLightLaf.setup();

            // 2. Configurações globais para arredondar componentes e combinar com seu tema roxo
            UIManager.put("Button.arc", 20);
            UIManager.put("Component.arc", 15);
            UIManager.put("TextComponent.arc", 15);
            UIManager.put("Component.focusColor", new Color(115, 70, 180));
            UIManager.put("ScrollBar.width", 8);
            UIManager.put("ScrollBar.thumbArc", 999);
        } catch (Exception e) {
            System.err.println("Erro ao inicializar o FlatLaf: " + e.getMessage());
        }

        // 3. Inicia a interface gráfica
        SwingUtilities.invokeLater(() -> {
            new LoginView().setVisible(true);
        });
    }
}