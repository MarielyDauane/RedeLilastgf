package view.Comunidade;

import view.Componentes.Icones;
import view.Componentes.Tema;
import controller.ComunidadeController;
import controller.MensagemController;
import model.Comunidade;
import model.Mensagem;
import model.Usuario;
import util.ImagemUtil;
import util.Mensagens;
import util.Tarefa;
import view.Componentes.Botoes;
import view.Componentes.CartaoArredondado;
import view.Componentes.EscolherImagem;
import view.Componentes.LinhaMensagem;
import view.Componentes.ListaVertical;
import view.Componentes.Medalha;
import view.Componentes.Pilha;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;


public class PainelChat extends JPanel {

    private static final int INTERVALO_MS = 3000;

    private final MensagemController controller = new MensagemController();
    private final ComunidadeController comunidades = new ComunidadeController();
    private final Usuario usuario;
    private final Runnable aoVoltar;

    private final ListaVertical lista = new ListaVertical(6);
    private final JScrollPane rolagem = new JScrollPane(lista);
    private final List<LinhaMensagem> linhas = new ArrayList<>();
    private final JTextField campo = new JTextField();
    private final JButton botaoEnviar = Botoes.primario("Enviar", Icones.enviar(16, Tema.BRANCO));
    private final JButton botaoAnexar = Botoes.contorno("", Tema.PRIMARIA_ESCURA, Icones.imagem(18, Tema.PRIMARIA_ESCURA));
    private final JPanel faixaAnexo = new JPanel(new BorderLayout());
    private final JLabel miniaturaAnexo = new JLabel();
    private final JPanel cabecalho = new JPanel(new BorderLayout());
    private final Timer relogio = new Timer(INTERVALO_MS, e -> buscarNovas());

    private Comunidade comunidade;
    private byte[] anexo;
    private int ultimoId;
    private boolean buscando;

    public PainelChat(Usuario usuario, Runnable aoVoltar) {
        this.usuario = usuario;
        this.aoVoltar = aoVoltar;
        setLayout(new BorderLayout(0, 14));
        setBackground(Tema.FUNDO_APP);
        setBorder(new EmptyBorder(22, 28, 14, 20));

        cabecalho.setOpaque(false);
        add(cabecalho, BorderLayout.NORTH);

        CartaoArredondado painelMensagens = new CartaoArredondado(Tema.BRANCO, null, 24, true);
        painelMensagens.setPreenchimento(10, 12);
        painelMensagens.setLayout(new BorderLayout());
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(24);
        painelMensagens.add(rolagem, BorderLayout.CENTER);
        add(painelMensagens, BorderLayout.CENTER);

        add(criarBarraDeEnvio(), BorderLayout.SOUTH);
        relogio.setRepeats(true);
    }

    private JPanel criarBarraDeEnvio() {
        botaoAnexar.setToolTipText("Enviar imagem");
        botaoAnexar.setMargin(new Insets(9, 12, 9, 12));
        botaoAnexar.addActionListener(e -> escolherImagem());

        JLabel aviso = new JLabel("Imagem pronta para enviar. Se quiser, escreva uma legenda.");
        aviso.setFont(Tema.fonte(Font.PLAIN, 13));
        aviso.setForeground(Tema.TEXTO_SUAVE);
        JButton remover = Botoes.contorno("Remover", Tema.PRIMARIA_ESCURA, Icones.fechar(14, Tema.PRIMARIA_ESCURA));
        remover.addActionListener(e -> limparAnexo());
        CartaoArredondado cartaoAnexo = new CartaoArredondado(Tema.BRANCO, null, 22, true);
        cartaoAnexo.setPreenchimento(8, 14);
        cartaoAnexo.setLayout(new BorderLayout(12, 0));
        cartaoAnexo.add(miniaturaAnexo, BorderLayout.WEST);
        cartaoAnexo.add(aviso, BorderLayout.CENTER);
        cartaoAnexo.add(remover, BorderLayout.EAST);
        faixaAnexo.setOpaque(false);
        faixaAnexo.add(cartaoAnexo, BorderLayout.CENTER);
        faixaAnexo.setVisible(false);

        campo.putClientProperty("JTextField.placeholderText", "Escreva uma mensagem...");
        campo.setMargin(new Insets(10, 14, 10, 14));
        campo.setFont(Tema.fonte(Font.PLAIN, 14));
        campo.addActionListener(e -> enviar());
        botaoEnviar.addActionListener(e -> enviar());

        CartaoArredondado barra = new CartaoArredondado(Tema.BRANCO, null, 30, true);
        barra.setPreenchimento(8, 10);
        barra.setLayout(new BorderLayout(10, 0));
        barra.add(botaoAnexar, BorderLayout.WEST);
        barra.add(campo, BorderLayout.CENTER);
        barra.add(botaoEnviar, BorderLayout.EAST);

        JPanel conjunto = new JPanel(new BorderLayout(0, 8));
        conjunto.setOpaque(false);
        conjunto.add(faixaAnexo, BorderLayout.NORTH);
        conjunto.add(barra, BorderLayout.CENTER);
        return conjunto;
    }


    private void escolherImagem() {
        if (comunidade == null) {
            return;
        }
        File arquivo = EscolherImagem.escolher(this);
        if (arquivo == null) {
            return;
        }
        botaoAnexar.setEnabled(false);
        Tarefa.executar(() -> controller.prepararImagem(arquivo), bytes -> {
            botaoAnexar.setEnabled(true);
            definirAnexo(bytes);
        }, erro -> {
            botaoAnexar.setEnabled(true);
            Mensagens.erro(this, erro);
        });
    }

    private void definirAnexo(byte[] bytes) {
        BufferedImage img = ImagemUtil.decodificar(bytes);
        if (img == null) {
            return;
        }
        anexo = bytes;
        miniaturaAnexo.setIcon(new ImageIcon(ImagemUtil.caber(img, 64, 64)));
        faixaAnexo.setVisible(true);
        faixaAnexo.revalidate();
        campo.requestFocusInWindow();
    }

    private void limparAnexo() {
        anexo = null;
        miniaturaAnexo.setIcon(null);
        faixaAnexo.setVisible(false);
        faixaAnexo.revalidate();
    }


    private void trocarFoto() {
        Comunidade alvo = comunidade;
        if (alvo == null) {
            return;
        }
        File arquivo = EscolherImagem.escolher(this);
        if (arquivo == null) {
            return;
        }
        Tarefa.executar(() -> {
            byte[] foto = comunidades.prepararFoto(arquivo);
            comunidades.trocarFoto(alvo.getIdComunidade(), usuario.getIdPessoa(), foto);
            return foto;
        }, foto -> {
            if (alvo == comunidade) {
                comunidade = alvo.comFoto(foto);
                montarCabecalho(comunidade);
            }
        }, erro -> Mensagens.erro(this, erro));
    }

    private void montarCabecalho(Comunidade c) {
        cabecalho.removeAll();
        CartaoArredondado cartao = new CartaoArredondado(Tema.BRANCO, null, 24, true);
        cartao.setPreenchimento(12, 18);
        cartao.setLayout(new BorderLayout());

        JButton voltar = Botoes.contorno("Voltar", Tema.PRIMARIA_ESCURA, Icones.seta(16, Tema.PRIMARIA_ESCURA));
        voltar.addActionListener(e -> sair());

        Color[] par = Tema.parMedalha(c.getNome());
        JLabel nome = new JLabel(c.getNome());
        nome.setFont(Tema.fonte(Font.BOLD, 19));
        nome.setForeground(Tema.PRIMARIA_ESCURA);
        int n = c.getTotalMembros();
        JLabel info = new JLabel("Criada por " + c.getNomeCriador() + "  ·  " + n + (n == 1 ? " membro" : " membros"));
        info.setFont(Tema.fonte(Font.PLAIN, 13));
        info.setForeground(Tema.TEXTO_SUAVE);

        JPanel linha = new JPanel();
        linha.setOpaque(false);
        linha.setLayout(new BoxLayout(linha, BoxLayout.X_AXIS));
        linha.add(voltar);
        linha.add(Box.createHorizontalStrut(18));
        linha.add(new Medalha(48, par[0], par[1], Icones::grupo, c.getFoto()));
        linha.add(Box.createHorizontalStrut(14));
        linha.add(new Pilha(0).adicionar(nome, 2).adicionar(info, 0));
        linha.add(Box.createHorizontalGlue());
        if (c.getIdCriador() == usuario.getIdPessoa()) {
            JButton trocar = Botoes.contorno("Trocar foto", Tema.PRIMARIA_ESCURA, Icones.imagem(16, Tema.PRIMARIA_ESCURA));
            trocar.addActionListener(e -> trocarFoto());
            linha.add(trocar);
        }
        cartao.add(linha, BorderLayout.CENTER);
        cabecalho.add(cartao, BorderLayout.CENTER);
        cabecalho.revalidate();
        cabecalho.repaint();
    }


    public void abrir(Comunidade c) {
        mostrarConversa(c, new ArrayList<>());
        campo.setText("");
        Tarefa.executar(() -> controller.carregarHistorico(c.getIdComunidade(), usuario.getIdPessoa()),
                lista -> {
                    if (c != comunidade) {
                        return;
                    }
                    mostrarMensagens(lista);
                    rolarParaOFim();
                    relogio.start();
                    campo.requestFocusInWindow();
                },
                erro -> Mensagens.erro(this, erro));
    }

    public void mostrarConversa(Comunidade c, List<Mensagem> mensagens) {
        this.comunidade = c;
        this.ultimoId = 0;
        this.buscando = false;
        limparAnexo();
        linhas.clear();
        montarCabecalho(c);
        mostrarMensagens(mensagens);
    }

    public void pausar() {
        relogio.stop();
    }

    public void retomar() {
        if (comunidade != null) {
            relogio.start();
            buscarNovas();
        }
    }

    private void sair() {
        relogio.stop();
        comunidade = null;
        aoVoltar.run();
    }


    private void buscarNovas() {
        if (comunidade == null || buscando) {
            return;
        }
        buscando = true;
        Comunidade alvo = comunidade;
        Tarefa.executar(() -> controller.buscarNovas(alvo.getIdComunidade(), usuario.getIdPessoa(), ultimoId),
                novas -> {
                    buscando = false;
                    if (alvo == comunidade && !novas.isEmpty()) {
                        boolean noFim = estaNoFim();
                        mostrarMensagens(novas);
                        if (noFim || novas.stream().anyMatch(m -> m.getIdPessoa() == usuario.getIdPessoa())) {
                            rolarParaOFim();
                        }
                    }
                },
                erro -> {
                    buscando = false;
                    erro.printStackTrace();
                });
    }

    private void enviar() {
        if (comunidade == null) {
            return;
        }
        String texto = campo.getText();
        byte[] imagem = anexo;
        if (texto.isBlank() && imagem == null) {
            return;
        }
        Comunidade alvo = comunidade;
        botaoEnviar.setEnabled(false);
        botaoAnexar.setEnabled(false);
        Tarefa.executar(() -> {
            controller.enviar(alvo.getIdComunidade(), usuario.getIdPessoa(), texto, imagem);
            return null;
        }, v -> {
            botaoEnviar.setEnabled(true);
            botaoAnexar.setEnabled(true);
            limparAnexo();
            campo.setText("");
            campo.requestFocusInWindow();
            buscarNovas();
        }, erro -> {
            botaoEnviar.setEnabled(true);
            botaoAnexar.setEnabled(true);
            Mensagens.erro(this, erro);
        });
    }

    public void mostrarMensagens(List<Mensagem> mensagens) {
        for (Mensagem m : mensagens) {
            linhas.add(new LinhaMensagem(m, m.getIdPessoa() == usuario.getIdPessoa()));
            ultimoId = Math.max(ultimoId, m.getIdMensagem());
        }
        mostrarLinhas();
    }

    private void mostrarLinhas() {
        lista.setItens(linhas, "Ninguém escreveu por aqui ainda. Seja a primeira!");
    }

    private boolean estaNoFim() {
        JScrollBar barra = rolagem.getVerticalScrollBar();
        return barra.getValue() + barra.getVisibleAmount() >= barra.getMaximum() - 60;
    }

    private void rolarParaOFim() {
        Timer t = new Timer(90, e -> {
            JScrollBar barra = rolagem.getVerticalScrollBar();
            barra.setValue(barra.getMaximum());
        });
        t.setRepeats(false);
        SwingUtilities.invokeLater(t::start);
    }
}
