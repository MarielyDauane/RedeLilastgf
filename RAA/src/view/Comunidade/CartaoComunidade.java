package view.Comunidade;

import view.Componentes.Icones;
import view.Componentes.Tema;
import model.Comunidade;
import view.Componentes.CartaoArredondado;
import view.Componentes.Medalha;
import view.Componentes.Pilha;
import view.Componentes.TextoQuebrado;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

public class CartaoComunidade extends CartaoArredondado {

    public CartaoComunidade(Comunidade c, String meta, JComponent acao) {
        super(Tema.BRANCO, null, 22, true);
        setPreenchimento(18, 22);
        setLayout(new BorderLayout(18, 0));

        Color[] par = Tema.parMedalha(c.getNome());
        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.setOpaque(false);
        esquerda.add(new Medalha(58, par[0], par[1], Icones::grupo, c.getFoto()), BorderLayout.NORTH);

        JLabel nome = new JLabel(c.getNome());
        nome.setFont(Tema.fonte(Font.BOLD, 18));
        nome.setForeground(Tema.PRIMARIA_ESCURA);

        JLabel info = new JLabel(meta);
        info.setFont(Tema.fonte(Font.PLAIN, 13));
        info.setForeground(Tema.TEXTO_SUAVE);

        TextoQuebrado descricao = new TextoQuebrado(c.getDescricao());
        descricao.setFont(Tema.fonte(Font.PLAIN, 14));
        descricao.setForeground(Tema.TEXTO);

        Pilha centro = new Pilha(4);
        centro.adicionar(nome, 2);
        centro.adicionar(info, 10);
        centro.adicionar(descricao, 0);

        JPanel direita = new JPanel(new BorderLayout());
        direita.setOpaque(false);
        direita.setBorder(new EmptyBorder(0, 8, 0, 0));
        direita.add(acao, BorderLayout.NORTH);

        add(esquerda, BorderLayout.WEST);
        add(centro, BorderLayout.CENTER);
        add(direita, BorderLayout.EAST);
    }
}
