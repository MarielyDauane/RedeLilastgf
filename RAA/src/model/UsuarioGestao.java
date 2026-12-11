package model;

import java.time.LocalDateTime;

/** Visão de uma conta para a tela de gestão de usuárias (RFA03, RFA04). */
public class UsuarioGestao {

    private int idPessoa;
    private String nome;
    private String email;
    private String tipo;
    private StatusCadastro status;
    private LocalDateTime dataCadastro;
    private String curso;
    private String nomeAnalisadoPor;
    private LocalDateTime dataAnalise;
    private int totalRelatos;
    private int totalComunicados;

    public int getIdPessoa() { return idPessoa; }
    public void setIdPessoa(int idPessoa) { this.idPessoa = idPessoa; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public StatusCadastro getStatus() { return status; }
    public void setStatus(StatusCadastro status) { this.status = status; }

    public LocalDateTime getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDateTime dataCadastro) { this.dataCadastro = dataCadastro; }

    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }

    public String getNomeAnalisadoPor() { return nomeAnalisadoPor; }
    public void setNomeAnalisadoPor(String nomeAnalisadoPor) { this.nomeAnalisadoPor = nomeAnalisadoPor; }

    public LocalDateTime getDataAnalise() { return dataAnalise; }
    public void setDataAnalise(LocalDateTime dataAnalise) { this.dataAnalise = dataAnalise; }

    public int getTotalRelatos() { return totalRelatos; }
    public void setTotalRelatos(int totalRelatos) { this.totalRelatos = totalRelatos; }

    public int getTotalComunicados() { return totalComunicados; }
    public void setTotalComunicados(int totalComunicados) { this.totalComunicados = totalComunicados; }

    public boolean isAluna() {
        return "ALUNO".equalsIgnoreCase(tipo) || "ALUNA".equalsIgnoreCase(tipo);
    }

    public boolean isAdministrador() {
        return TipoUsuario.ADMINISTRADOR.name().equalsIgnoreCase(tipo);
    }

    /** "ALUNO" -> "Aluna", "GESTOR_INSTITUCIONAL" -> "Gestão institucional"... */
    public String getTipoRotulo() {
        if (tipo == null) return "-";
        return switch (tipo.toUpperCase()) {
            case "ALUNO", "ALUNA" -> "Aluna";
            case "ADMINISTRADOR" -> "Administração";
            case "VOLUNTARIO" -> "Voluntária";
            case "GESTOR_INSTITUCIONAL", "GESTOR" -> "Gestão institucional";
            default -> tipo;
        };
    }
}
