package model;

import java.util.EnumMap;
import java.util.Map;

/** Números do painel inicial da administração. */
public class ResumoAdministracao {

    private final Map<StatusRelato, Integer> relatosPorStatus = new EnumMap<>(StatusRelato.class);
    private final Map<CategoriaRelato, Integer> aprovadosPorCategoria = new EnumMap<>(CategoriaRelato.class);
    private int cadastrosPendentes;
    private int cadastrosAtrasados;
    private int usuariasAtivas;
    private int comunidadesPendentes;
    private Double horasMediaModeracao;

    public int relatos(StatusRelato status) {
        return relatosPorStatus.getOrDefault(status, 0);
    }

    public int relatosAguardando() {
        return relatos(StatusRelato.PENDENTE) + relatos(StatusRelato.EM_ANALISE);
    }

    public Map<StatusRelato, Integer> getRelatosPorStatus() { return relatosPorStatus; }
    public Map<CategoriaRelato, Integer> getAprovadosPorCategoria() { return aprovadosPorCategoria; }

    public int getCadastrosPendentes() { return cadastrosPendentes; }
    public void setCadastrosPendentes(int v) { this.cadastrosPendentes = v; }

    public int getCadastrosAtrasados() { return cadastrosAtrasados; }
    public void setCadastrosAtrasados(int v) { this.cadastrosAtrasados = v; }

    public int getUsuariasAtivas() { return usuariasAtivas; }
    public void setUsuariasAtivas(int v) { this.usuariasAtivas = v; }

    public int getComunidadesPendentes() { return comunidadesPendentes; }
    public void setComunidadesPendentes(int v) { this.comunidadesPendentes = v; }

    public Double getHorasMediaModeracao() { return horasMediaModeracao; }
    public void setHorasMediaModeracao(Double v) { this.horasMediaModeracao = v; }
}
