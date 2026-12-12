package view.Adm;

import controller.AdministradorController;
import model.StatusCadastro;
import model.UsuarioGestao;
import util.Mensagens;
import util.Tarefa;
import view.Componentes.Botoes;
import view.Componentes.CartaoArredondado;
import view.Componentes.Tema;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RFA04 (aprovar/rejeitar pedidos de conta) e RFA03 (excluir conta/perfil).
 */
class PainelGestaoUsuarias extends JPanel implements JanelaAdministrador.Pagina {

    private enum Aba {
        PENDENTES("Pendentes", StatusCadastro.PENDENTE),
        APROVADAS("Aprovadas", StatusCadastro.APROVADO),
        REJEITADAS("Rejeitadas", StatusCadastro.REJEITADO),
        TODAS("Todas", null);

        final String rotulo;
        final StatusCadastro status;

        Aba(String rotulo, StatusCadastro status) {
            this.rotulo = rotulo;
            this.status = status;
        }

        boolean aceita(UsuarioGestao u) {
            return status == null || u.getStatus() == status;
        }
    }

    private final AdministradorController controller;
    private final JanelaAdministrador janela;

    private List<UsuarioGestao> todas = new ArrayList<>();
    private final List<UsuarioGestao> visiveis = new ArrayList<>();
    private Aba abaAtual = Aba.PENDENTES;
    private Integer idSelecionado;

    private final JToggleButton[] chips = new JToggleButton[Aba.values().length];
    private final JTextField busca = ComponentesAdm.campoBusca("Buscar por nome ou e-mail");
    private final ModeloTabela modelo = new ModeloTabela();
    private final JTable tabela = ComponentesAdm.tabela(modelo);
    private final JPanel areaTabela = new JPanel(new BorderLayout());
    private final JPanel detalhe = new JPanel(new BorderLayout());

    PainelGestaoUsuarias(AdministradorController controller, JanelaAdministrador janela) {
        super(new BorderLayout(0, 18));
        this.controller = controller;
        this.janela = janela;
        setOpaque(false);

        add(criarBarraFiltros(), BorderLayout.NORTH);
        add(criarCorpo(), BorderLayout.CENTER);
        mostrarDetalhe(null);
        recarregar();
    }

    @Override
    public void recarregar() {
        Tarefa.executar(controller::listarUsuarios, lista -> {
            todas = lista;
            for (Aba a : Aba.values()) {
                long n = todas.stream().filter(a::aceita).count();
                chips[a.ordinal()].setText(a.rotulo + "  " + n);
            }
            aplicarFiltros();
        }, e -> Mensagens.erro(this, e));
    }

    private void aplicarFiltros() {
        String termo = normalizar(busca.getText());
        Integer manter = idSelecionado;

        visiveis.clear();
        for (UsuarioGestao u : todas) {
            if (!abaAtual.aceita(u)) continue;
            if (!termo.isEmpty() && !normalizar(u.getNome() + " " + u.getEmail()).contains(termo)) continue;
            visiveis.add(u);
        }
        modelo.fireTableDataChanged();

        areaTabela.removeAll();
        if (visiveis.isEmpty()) {
            String msg = abaAtual == Aba.PENDENTES && termo.isEmpty()
                    ? "Nenhum pedido de cadastro aguardando análise."
                    : "Nenhuma conta encontrada com esse filtro.";
            areaTabela.add(ComponentesAdm.estadoVazio(IconesAdm.pessoas(36, Tema.TEXTO_DESABILITADO),
                    "Nada por aqui", msg), BorderLayout.CENTER);
        } else {
            areaTabela.add(ComponentesAdm.rolagem(tabela), BorderLayout.CENTER);
        }
        areaTabela.revalidate();
        areaTabela.repaint();

        int linha = -1;
        for (int i = 0; i < visiveis.size(); i++) {
            if (manter != null && visiveis.get(i).getIdPessoa() == manter) linha = i;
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

        busca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltros(); }
        });

        // Duas linhas: abas em cima e a busca embaixo (cabem na largura padrão da janela)
        barra.add(abas, BorderLayout.NORTH);
        barra.add(busca, BorderLayout.CENTER);
        return barra;
    }

    private JComponent criarCorpo() {
        // Nome e e-mail dividem a mesma coluna (em duas linhas); as demais têm largura mínima
        // suficiente para o texto não ser cortado. Só a coluna do nome cede espaço quando a janela encolhe.
        tabela.getColumnModel().getColumn(0).setPreferredWidth(260);
        tabela.getColumnModel().getColumn(0).setCellRenderer(new RenderizadorNomeEmail());
        tabela.getColumnModel().getColumn(1).setPreferredWidth(160);
        tabela.getColumnModel().getColumn(1).setMinWidth(160);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(2).setMinWidth(100);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(130);
        tabela.getColumnModel().getColumn(3).setMinWidth(130);
        tabela.getColumnModel().getColumn(3).setCellRenderer(ComponentesAdm.renderizadorPilula(
                v -> ComponentesAdm.cor((StatusCadastro) v), v -> ((StatusCadastro) v).getRotulo()));
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int i = tabela.getSelectedRow();
            UsuarioGestao u = i >= 0 && i < visiveis.size() ? visiveis.get(i) : null;
            idSelecionado = u == null ? null : u.getIdPessoa();
            mostrarDetalhe(u);
        });

        CartaoArredondado cartaoTabela = ComponentesAdm.cartao();
        cartaoTabela.setPreenchimento(6, 6);
        areaTabela.setOpaque(false);
        cartaoTabela.add(areaTabela, BorderLayout.CENTER);

        CartaoArredondado cartaoDetalhe = ComponentesAdm.cartao();
        cartaoDetalhe.setPreenchimento(22, 22);
        cartaoDetalhe.setPreferredSize(new Dimension(330, 0));
        detalhe.setOpaque(false);
        cartaoDetalhe.add(detalhe, BorderLayout.CENTER);

        JPanel corpo = new JPanel(new BorderLayout(18, 0));
        corpo.setOpaque(false);
        corpo.add(cartaoTabela, BorderLayout.CENTER);
        corpo.add(cartaoDetalhe, BorderLayout.EAST);
        return corpo;
    }

    private void mostrarDetalhe(UsuarioGestao u) {
        detalhe.removeAll();
        if (u == null) {
            detalhe.add(ComponentesAdm.estadoVazio(IconesAdm.pessoas(36, Tema.TEXTO_DESABILITADO),
                    "Selecione uma conta", "Os dados do cadastro aparecem aqui."), BorderLayout.CENTER);
            detalhe.revalidate();
            detalhe.repaint();
            return;
        }

        JPanel conteudo = new JPanel();
        conteudo.setOpaque(false);
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));

        ComponentesAdm.Avatar avatar = new ComponentesAdm.Avatar(u.getNome(), 64);
        JLabel nome = ComponentesAdm.texto(u.getNome(), Font.BOLD, 18, Tema.TEXTO);
        JLabel email = ComponentesAdm.texto(u.getEmail(), Font.PLAIN, 13, Tema.TEXTO_SUAVE);
        JLabel status = ComponentesAdm.pilula(u.getStatus().getRotulo(), ComponentesAdm.cor(u.getStatus()));
        for (JComponent c : new JComponent[]{avatar, nome, email, status}) c.setAlignmentX(Component.LEFT_ALIGNMENT);

        conteudo.add(avatar);
        conteudo.add(Box.createVerticalStrut(12));
        conteudo.add(nome);
        conteudo.add(Box.createVerticalStrut(2));
        conteudo.add(email);
        conteudo.add(Box.createVerticalStrut(12));
        conteudo.add(status);
        conteudo.add(Box.createVerticalStrut(16));
        conteudo.add(ComponentesAdm.separador());
        conteudo.add(Box.createVerticalStrut(6));

        conteudo.add(ComponentesAdm.linhaDetalhe("Perfil", u.getTipoRotulo()));
        if (u.getCurso() != null) conteudo.add(ComponentesAdm.linhaDetalhe("Curso", u.getCurso()));
        conteudo.add(ComponentesAdm.linhaDetalhe("Pedido em", ComponentesAdm.dataHora(u.getDataCadastro())));
        if (u.isAluna()) {
            conteudo.add(ComponentesAdm.linhaDetalhe("Relatos enviados", String.valueOf(u.getTotalRelatos())));
        } else {
            conteudo.add(ComponentesAdm.linhaDetalhe("Comunicados enviados", String.valueOf(u.getTotalComunicados()), 150));
        }
        if (u.getNomeAnalisadoPor() != null) {
            conteudo.add(ComponentesAdm.linhaDetalhe("Analisado por", u.getNomeAnalisadoPor()));
            conteudo.add(ComponentesAdm.linhaDetalhe("Análise em", ComponentesAdm.dataHora(u.getDataAnalise())));
        }

        // RNFA02: pedido pendente há mais de 24h
        if (u.getStatus() == StatusCadastro.PENDENTE && u.getDataCadastro() != null) {
            long horas = Duration.between(u.getDataCadastro(), LocalDateTime.now()).toHours();
            if (horas >= 24) {
                conteudo.add(Box.createVerticalStrut(10));
                JLabel alerta = ComponentesAdm.pilula("Aguardando há " + horas + " h · prazo de 24h excedido",
                        ComponentesAdm.VERMELHO);
                alerta.setAlignmentX(Component.LEFT_ALIGNMENT);
                conteudo.add(alerta);
            }
        }

        detalhe.add(conteudo, BorderLayout.NORTH);
        detalhe.add(criarAcoes(u), BorderLayout.SOUTH);
        detalhe.revalidate();
        detalhe.repaint();
    }

    private JComponent criarAcoes(UsuarioGestao u) {
        JPanel acoes = new JPanel(new BorderLayout());
        acoes.setOpaque(false);
        acoes.setBorder(new EmptyBorder(16, 0, 0, 0));

        // Conta de administração: outro administrador pode aprovar/rejeitar o pedido;
        // a própria conta e contas já analisadas não têm ações.
        boolean propriaConta = u.getIdPessoa() == controller.getLogada().getIdPessoa();
        if (u.isAdministrador() && (propriaConta || u.getStatus() != StatusCadastro.PENDENTE)) {
            String aviso = propriaConta
                    ? "Esta é a sua conta: sem ações disponíveis."
                    : "Conta de administração: sem ações disponíveis.";
            acoes.add(ComponentesAdm.texto(aviso, Font.PLAIN, 12, Tema.TEXTO_SUAVE), BorderLayout.WEST);
            return acoes;
        }

        List<JComponent> botoes = new ArrayList<>();

        if (u.getStatus() != StatusCadastro.PENDENTE && !u.isAdministrador()) {
            JButton excluir = Botoes.contorno("Excluir conta", ComponentesAdm.VERMELHO,
                    IconesAdm.lixeira(15, ComponentesAdm.VERMELHO));
            excluir.addActionListener(e -> confirmarEExecutar(
                    "Excluir a conta de " + u.getNome() + "?\n\n"
                            + "O perfil e os " + u.getTotalRelatos() + " relato(s) dela serão apagados.\n"
                            + "Esta ação não pode ser desfeita.",
                    "Excluir conta", () -> controller.excluirConta(u), "Conta excluída."));
            botoes.add(excluir);
        }
        if (u.getStatus() == StatusCadastro.PENDENTE) {
            JButton rejeitar = Botoes.contorno("Rejeitar", ComponentesAdm.VERMELHO,
                    IconesAdm.fechar(15, ComponentesAdm.VERMELHO));
            rejeitar.addActionListener(e -> confirmarEExecutar(
                    "Rejeitar o pedido de cadastro de " + u.getNome() + "?\nEla não conseguirá entrar no sistema.",
                    "Rejeitar cadastro", () -> controller.rejeitarCadastro(u), "Cadastro rejeitado."));
            botoes.add(rejeitar);
        }
        if (u.getStatus() != StatusCadastro.APROVADO) {
            JButton aprovar = Botoes.primario("Aprovar", IconesAdm.check(15, Tema.BRANCO));
            aprovar.putClientProperty("FlatLaf.style",
                    "arc: 999; borderWidth: 0; background: #2F8A64; hoverBackground: #277555; pressedBackground: #1F5E44");
            aprovar.addActionListener(e -> confirmarEExecutar(
                    "Aprovar o cadastro de " + u.getNome() + "?\n"
                            + (u.isAluna() ? "Ela poderá entrar e publicar relatos." : "Ela poderá entrar no sistema."),
                    "Aprovar cadastro", () -> controller.aprovarCadastro(u), "Cadastro aprovado."));
            botoes.add(aprovar);
        }
        acoes.add(ComponentesAdm.linhaBotoes(botoes.toArray(new JComponent[0])), BorderLayout.EAST);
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

    private class ModeloTabela extends AbstractTableModel {
        private final String[] colunas = {"Nome", "Perfil", "Pedido", "Situação"};

        @Override public int getRowCount() { return visiveis.size(); }
        @Override public int getColumnCount() { return colunas.length; }
        @Override public String getColumnName(int c) { return colunas[c]; }

        @Override
        public Object getValueAt(int linha, int coluna) {
            UsuarioGestao u = visiveis.get(linha);
            return switch (coluna) {
                case 0 -> u;
                case 1 -> u.getTipoRotulo();
                case 2 -> ComponentesAdm.tempoRelativo(u.getDataCadastro());
                default -> u.getStatus();
            };
        }
    }

    /** Nome (em negrito) com o e-mail logo abaixo, na mesma célula. */
    private static class RenderizadorNomeEmail extends JPanel implements javax.swing.table.TableCellRenderer {
        private final JLabel nome = ComponentesAdm.texto("", Font.BOLD, 13, Tema.TEXTO);
        private final JLabel email = ComponentesAdm.texto("", Font.PLAIN, 12, Tema.TEXTO_SUAVE);

        RenderizadorNomeEmail() {
            super(new java.awt.GridLayout(2, 1, 0, 1));
            setBorder(new EmptyBorder(8, 16, 8, 8));
            add(nome);
            add(email);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                                                       boolean foco, int row, int col) {
            UsuarioGestao u = (UsuarioGestao) value;
            nome.setText(u == null ? "" : u.getNome());
            email.setText(u == null ? "" : u.getEmail());
            setToolTipText(u == null ? null : u.getNome() + " - " + u.getEmail());
            setBackground(sel ? table.getSelectionBackground() : table.getBackground());
            return this;
        }
    }
}
