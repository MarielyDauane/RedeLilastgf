package view.Adm;

import controller.AdministradorController;
import model.CategoriaRelato;
import model.RelatoModeracao;
import model.StatusRelato;
import util.Mensagens;
import util.Tarefa;
import view.Componentes.Botoes;
import view.Componentes.CartaoArredondado;
import view.Componentes.Tema;
import view.Componentes.TextoQuebrado;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RFA01 (aprovar/rejeitar) e RFA02 (excluir relato moderado).
 * Abas por situação, busca, filtro por categoria, tabela e painel de detalhe.
 */
class PainelModeracaoRelatos extends JPanel implements JanelaAdministrador.Pagina {

    private enum Aba {
        AGUARDANDO("Aguardando"), APROVADOS("Aprovados"), REJEITADOS("Rejeitados");

        final String rotulo;

        Aba(String rotulo) { this.rotulo = rotulo; }

        boolean aceita(StatusRelato s) {
            return switch (this) {
                case AGUARDANDO -> s.aguardandoModeracao();
                case APROVADOS -> s == StatusRelato.APROVADO;
                case REJEITADOS -> s == StatusRelato.REJEITADO;
            };
        }
    }

    private final AdministradorController controller;
    private final JanelaAdministrador janela;

    private List<RelatoModeracao> todos = new ArrayList<>();
    private final List<RelatoModeracao> visiveis = new ArrayList<>();
    private Aba abaAtual = Aba.AGUARDANDO;
    private Integer idSelecionado;

    private final JToggleButton[] chips = new JToggleButton[Aba.values().length];
    private final JTextField busca = ComponentesAdm.campoBusca("Buscar por título, local ou autora");
    private final JComboBox<Object> filtroCategoria = new JComboBox<>();
    private final ModeloTabela modelo = new ModeloTabela();
    private final JTable tabela = ComponentesAdm.tabela(modelo);
    private final JPanel areaTabela = new JPanel(new BorderLayout());
    private final JPanel detalhe = new JPanel(new BorderLayout());

    PainelModeracaoRelatos(AdministradorController controller, JanelaAdministrador janela) {
        super(new BorderLayout(0, 18));
        this.controller = controller;
        this.janela = janela;
        setOpaque(false);

        add(criarBarraFiltros(), BorderLayout.NORTH);
        add(criarCorpo(), BorderLayout.CENTER);
        mostrarDetalhe(null);
        recarregar();
    }

    // ------------------------------------------------------------------
    // Dados
    // ------------------------------------------------------------------

    @Override
    public void recarregar() {
        Tarefa.executar(controller::listarTodosRelatos, lista -> {
            todos = lista;
            atualizarContagens();
            aplicarFiltros();
        }, e -> Mensagens.erro(this, e));
    }

    private void atualizarContagens() {
        for (Aba a : Aba.values()) {
            long n = todos.stream().filter(r -> a.aceita(r.getStatus())).count();
            chips[a.ordinal()].setText(a.rotulo + "  " + n);
        }
    }

    private void aplicarFiltros() {
        String termo = normalizar(busca.getText());
        Object cat = filtroCategoria.getSelectedItem();
        Integer manter = idSelecionado;

        visiveis.clear();
        for (RelatoModeracao r : todos) {
            if (!abaAtual.aceita(r.getStatus())) continue;
            if (cat instanceof CategoriaRelato c && r.getCategoria() != c) continue;
            if (!termo.isEmpty()) {
                String alvo = normalizar(r.getTitulo() + " " + r.getLocal() + " " + r.getNomeAutora());
                if (!alvo.contains(termo)) continue;
            }
            visiveis.add(r);
        }
        modelo.fireTableDataChanged();

        areaTabela.removeAll();
        if (visiveis.isEmpty()) {
            String msg = switch (abaAtual) {
                case AGUARDANDO -> "Nenhum relato aguardando moderação.";
                case APROVADOS -> "Nenhum relato aprovado encontrado.";
                case REJEITADOS -> "Nenhum relato rejeitado encontrado.";
            };
            areaTabela.add(ComponentesAdm.estadoVazio(IconesAdm.documento(36, Tema.TEXTO_DESABILITADO),
                    "Nada por aqui", termo.isEmpty() && cat instanceof String ? msg : "Tente outro filtro ou busca."),
                    BorderLayout.CENTER);
        } else {
            areaTabela.add(ComponentesAdm.rolagem(tabela), BorderLayout.CENTER);
        }
        areaTabela.revalidate();
        areaTabela.repaint();

        // Mantém a seleção se o relato continua visível; senão seleciona o primeiro.
        int linha = -1;
        for (int i = 0; i < visiveis.size(); i++) {
            if (manter != null && visiveis.get(i).getIdRelato() == manter) linha = i;
        }
        if (linha < 0 && !visiveis.isEmpty()) linha = 0;
        if (linha >= 0) {
            tabela.setRowSelectionInterval(linha, linha);
        } else {
            mostrarDetalhe(null);
        }
    }

    private static String normalizar(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }

    // ------------------------------------------------------------------
    // Montagem
    // ------------------------------------------------------------------

    private JComponent criarBarraFiltros() {
        JPanel barra = new JPanel(new BorderLayout(0, 10));
        barra.setOpaque(false);

        JPanel abas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        abas.setOpaque(false);
        abas.setBorder(new javax.swing.border.EmptyBorder(0, -8, 0, 0));
        ButtonGroup grupo = new ButtonGroup();
        for (Aba a : Aba.values()) {
            JToggleButton b = Botoes.chip(a.rotulo);
            b.setFont(Tema.fonte(Font.BOLD, 13));
            b.addActionListener(e -> {
                abaAtual = a;
                idSelecionado = null;
                aplicarFiltros();
            });
            grupo.add(b);
            abas.add(b);
            chips[a.ordinal()] = b;
        }
        chips[0].setSelected(true);

        filtroCategoria.addItem("Todas as categorias");
        for (CategoriaRelato c : CategoriaRelato.values()) filtroCategoria.addItem(c);
        filtroCategoria.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean foco) {
                Object texto = value instanceof CategoriaRelato c ? ComponentesAdm.rotulo(c) : value;
                return super.getListCellRendererComponent(list, texto, index, sel, foco);
            }
        });
        filtroCategoria.setPreferredSize(new Dimension(190, 38));
        filtroCategoria.setFont(Tema.fonte(Font.PLAIN, 13));
        filtroCategoria.putClientProperty("FlatLaf.style", "arc: 14");
        filtroCategoria.addActionListener(e -> aplicarFiltros());

        busca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltros(); }
        });

        // Duas linhas: abas em cima; busca e categoria embaixo (cabem na largura padrão da janela)
        JPanel filtros = new JPanel(new BorderLayout(10, 0));
        filtros.setOpaque(false);
        filtros.add(busca, BorderLayout.CENTER);
        filtros.add(filtroCategoria, BorderLayout.EAST);

        barra.add(abas, BorderLayout.NORTH);
        barra.add(filtros, BorderLayout.CENTER);
        return barra;
    }

    private JComponent criarCorpo() {
        tabela.getColumnModel().getColumn(0).setPreferredWidth(270);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(125);
        tabela.getColumnModel().getColumn(3).setCellRenderer(ComponentesAdm.renderizadorPilula(
                v -> ComponentesAdm.cor((StatusRelato) v), v -> ((StatusRelato) v).getRotulo()));
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int i = tabela.getSelectedRow();
            RelatoModeracao r = i >= 0 && i < visiveis.size() ? visiveis.get(i) : null;
            idSelecionado = r == null ? null : r.getIdRelato();
            mostrarDetalhe(r);
        });

        CartaoArredondado cartaoTabela = ComponentesAdm.cartao();
        cartaoTabela.setPreenchimento(6, 6);
        areaTabela.setOpaque(false);
        cartaoTabela.add(areaTabela, BorderLayout.CENTER);

        CartaoArredondado cartaoDetalhe = ComponentesAdm.cartao();
        cartaoDetalhe.setPreenchimento(20, 22);
        cartaoDetalhe.setPreferredSize(new Dimension(350, 0));
        detalhe.setOpaque(false);
        cartaoDetalhe.add(detalhe, BorderLayout.CENTER);

        JPanel corpo = new JPanel(new BorderLayout(18, 0));
        corpo.setOpaque(false);
        corpo.add(cartaoTabela, BorderLayout.CENTER);
        corpo.add(cartaoDetalhe, BorderLayout.EAST);
        return corpo;
    }

    // ------------------------------------------------------------------
    // Detalhe
    // ------------------------------------------------------------------

    private void mostrarDetalhe(RelatoModeracao r) {
        detalhe.removeAll();
        if (r == null) {
            detalhe.add(ComponentesAdm.estadoVazio(IconesAdm.escudo(36, Tema.TEXTO_DESABILITADO),
                    "Selecione um relato", "Os detalhes aparecem aqui."), BorderLayout.CENTER);
            detalhe.revalidate();
            detalhe.repaint();
            return;
        }

        // Cabeçalho
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(ComponentesAdm.pilula(r.getStatus().getRotulo(), ComponentesAdm.cor(r.getStatus())), BorderLayout.WEST);
        topo.add(ComponentesAdm.texto("Relato #" + r.getIdRelato(), Font.PLAIN, 12, Tema.TEXTO_SUAVE), BorderLayout.EAST);

        TextoQuebrado titulo = new TextoQuebrado(r.getTitulo());
        titulo.setFont(Tema.fonte(Font.BOLD, 18));
        titulo.setForeground(Tema.TEXTO);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(ComponentesAdm.linhaDetalhe("Categoria", ComponentesAdm.rotulo(r.getCategoria())));
        info.add(ComponentesAdm.linhaDetalhe("Local", r.getLocal()));
        info.add(ComponentesAdm.linhaDetalhe("Enviado em", ComponentesAdm.dataHora(r.getDataEnvio())));
        if (r.isAnonimo()) {
            info.add(ComponentesAdm.linhaDetalhe("No feed", "Anônima"));
            info.add(ComponentesAdm.linhaDetalhe("Identidade", r.getNomeAutora() + " (restrito)"));
        } else {
            info.add(ComponentesAdm.linhaDetalhe("Autora", r.getNomeAutora()));
        }
        if (r.getNomeModeradora() != null) {
            info.add(ComponentesAdm.linhaDetalhe("Moderado por", r.getNomeModeradora()));
            info.add(ComponentesAdm.linhaDetalhe("Decisão em", ComponentesAdm.dataHora(r.getDataModeracao())));
        }

        JPanel cabecalho = new JPanel();
        cabecalho.setOpaque(false);
        cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[]{topo, titulo, info}) c.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecalho.add(topo);
        cabecalho.add(Box.createVerticalStrut(14));
        cabecalho.add(titulo);
        cabecalho.add(Box.createVerticalStrut(10));
        cabecalho.add(ComponentesAdm.separador());
        cabecalho.add(Box.createVerticalStrut(6));
        cabecalho.add(info);
        cabecalho.add(Box.createVerticalStrut(6));
        cabecalho.add(ComponentesAdm.separador());
        cabecalho.add(Box.createVerticalStrut(14));
        JLabel lblRelato = ComponentesAdm.texto("RELATO", Font.BOLD, 11, Tema.TEXTO_SUAVE);
        lblRelato.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecalho.add(lblRelato);
        cabecalho.add(Box.createVerticalStrut(6));

        // Texto do relato (rolável)
        TextoQuebrado texto = new TextoQuebrado(r.getDescricao());
        texto.setFont(Tema.fonte(Font.PLAIN, 14));
        texto.setForeground(Tema.TEXTO);
        JScrollPane rolagem = new JScrollPane(texto);
        rolagem.setBorder(null);
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);

        detalhe.add(cabecalho, BorderLayout.NORTH);
        detalhe.add(rolagem, BorderLayout.CENTER);
        detalhe.add(criarAcoes(r), BorderLayout.SOUTH);
        detalhe.revalidate();
        detalhe.repaint();
    }

    private JComponent criarAcoes(RelatoModeracao r) {
        JPanel acoes = new JPanel(new BorderLayout());
        acoes.setOpaque(false);
        acoes.setBorder(new EmptyBorder(16, 0, 0, 0));

        if (r.getStatus().aguardandoModeracao()) {
            JButton rejeitar = Botoes.contorno("Rejeitar", ComponentesAdm.VERMELHO,
                    IconesAdm.fechar(15, ComponentesAdm.VERMELHO));
            JButton aprovar = Botoes.primario("Aprovar e publicar", IconesAdm.check(15, Tema.BRANCO));
            aprovar.putClientProperty("FlatLaf.style",
                    "arc: 999; borderWidth: 0; background: #2F8A64; hoverBackground: #277555; pressedBackground: #1F5E44");
            rejeitar.addActionListener(e -> confirmarEExecutar(
                    "Rejeitar o relato \"" + r.getTitulo() + "\"?\nEle não será publicado no feed.",
                    "Rejeitar relato", () -> controller.rejeitarRelato(r), "Relato rejeitado."));
            aprovar.addActionListener(e -> confirmarEExecutar(
                    "Aprovar e publicar o relato \"" + r.getTitulo() + "\" no feed?"
                            + (r.isAnonimo() ? "\nEle aparecerá como anônimo." : ""),
                    "Aprovar relato", () -> controller.aprovarRelato(r), "Relato aprovado e publicado."));
            acoes.add(ComponentesAdm.linhaBotoes(rejeitar, aprovar), BorderLayout.EAST);
        } else {
            JButton excluir = Botoes.contorno("Excluir relato", ComponentesAdm.VERMELHO,
                    IconesAdm.lixeira(15, ComponentesAdm.VERMELHO));
            excluir.addActionListener(e -> confirmarEExecutar(
                    "Excluir permanentemente o relato \"" + r.getTitulo() + "\"?\n"
                            + "Os comentários dele também serão apagados. Esta ação não pode ser desfeita.",
                    "Excluir relato", () -> controller.excluirRelato(r), "Relato excluído."));
            acoes.add(ComponentesAdm.linhaBotoes(excluir), BorderLayout.EAST);
        }
        return acoes;
    }

    private void confirmarEExecutar(String pergunta, String titulo, Runnable acao, String sucesso) {
        int resp = JOptionPane.showConfirmDialog(this, pergunta, titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (resp != JOptionPane.YES_OPTION) return;
        Tarefa.executar(() -> {
            acao.run();
            return true;
        }, ok -> {
            Mensagens.info(this, sucesso);
            recarregar();
            janela.atualizarContadores();
        }, e -> {
            Mensagens.erro(this, e);
            recarregar();
        });
    }

    // ------------------------------------------------------------------
    // Modelo da tabela
    // ------------------------------------------------------------------

    private class ModeloTabela extends AbstractTableModel {
        private final String[] colunas = {"Relato", "Categoria", "Enviado", "Situação"};

        @Override public int getRowCount() { return visiveis.size(); }
        @Override public int getColumnCount() { return colunas.length; }
        @Override public String getColumnName(int c) { return colunas[c]; }

        @Override
        public Object getValueAt(int linha, int coluna) {
            RelatoModeracao r = visiveis.get(linha);
            return switch (coluna) {
                case 0 -> r.getTitulo();
                case 1 -> ComponentesAdm.rotulo(r.getCategoria());
                case 2 -> ComponentesAdm.tempoRelativo(r.getDataEnvio());
                default -> r.getStatus();
            };
        }
    }
}
