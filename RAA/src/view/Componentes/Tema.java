package view.Componentes;

import model.StatusComunidade;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public final class Tema {

    public static final Color PRIMARIA = new Color(0x7C3FC8);
    public static final Color PRIMARIA_ESCURA = new Color(0x4B2285);
    public static final Color LILAS_CLARO = new Color(0xE9DFF5);
    public static final Color FUNDO_APP = new Color(0xF3EEFA);
    public static final Color FUNDO_SUAVE = new Color(0xF7F3FC);
    public static final Color BRANCO = Color.WHITE;

    public static final Color ACENTO = new Color(0xD94FAF);
    public static final Color ACENTO_ESCURO = new Color(0xB93C93);

    public static final Color MENU_TOPO = new Color(0x5A2A98);
    public static final Color MENU_BASE = new Color(0x2F1650);

    public static final Color DEGRADE_1 = new Color(0x6A35C0);
    public static final Color DEGRADE_2 = new Color(0xA94BCB);
    public static final Color DEGRADE_3 = new Color(0xE772C0);

    public static final Color TEXTO = new Color(0x2D2438);
    public static final Color TEXTO_SUAVE = new Color(0x6B6178);
    public static final Color TEXTO_DESABILITADO = new Color(0xB5ADC0);
    public static final Color BORDA = new Color(0xE3D8F2);

    public static final Color PENDENTE = new Color(0xC98410);
    public static final Color APROVADO = new Color(0x2F8A64);
    public static final Color REPROVADO = new Color(0xC9606B);

    public static final int MARGEM_SOMBRA = 9;

    private static final Color[][] PARES_MEDALHA = {
            {new Color(0x7C3FC8), new Color(0xB57BEA)},
            {new Color(0xD94FAF), new Color(0xF59AD8)},
            {new Color(0x4F6FE8), new Color(0x8FA9FF)},
            {new Color(0x25A99A), new Color(0x6FDCCB)},
            {new Color(0xEE8A3C), new Color(0xF8C48A)},
            {new Color(0x9B4FD6), new Color(0xE070C8)}
    };

    private static final String FAMILIA = escolherFamilia();

    private Tema() { }

    public static Color cor(StatusComunidade status) {
        return switch (status) {
            case PENDENTE -> PENDENTE;
            case APROVADO -> APROVADO;
            case REPROVADO -> REPROVADO;
        };
    }

    public static Color[] parMedalha(String chave) {
        return PARES_MEDALHA[Math.floorMod(chave == null ? 0 : chave.hashCode(), PARES_MEDALHA.length)];
    }

    public static Font fonte(int estilo, float tamanho) {
        return new Font(FAMILIA, estilo, 1).deriveFont(tamanho);
    }

    public static Font fonteMarca(int estilo, float tamanho) {
        Set<String> disponiveis = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Candara", "Trebuchet MS", "Segoe UI Semibold"}) {
            if (disponiveis.contains(f)) {
                return new Font(f, estilo, 1).deriveFont(tamanho);
            }
        }
        return fonte(estilo, tamanho);
    }

    private static String escolherFamilia() {
        Set<String> disponiveis = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "Helvetica Neue", "Ubuntu", "Noto Sans"}) {
            if (disponiveis.contains(f)) {
                return f;
            }
        }
        return Font.SANS_SERIF;
    }
}
