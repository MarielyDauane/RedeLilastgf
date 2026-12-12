package controller;

import dao.RelatoDao;
import model.Relato;
import model.Aluno;
import model.CategoriaRelato;
import model.StatusRelato;

import java.time.LocalDate;
import java.util.List;

public class RelatoController {
    private RelatoDao dao = new RelatoDao();

    public void criarRelato(String titulo, String descricao, String local, boolean anonimo, String categoria, int idAutor) {
        Relato relato = new Relato();
        relato.setTitulo(titulo);
        relato.setDescricao(descricao);
        relato.setLocal(local);

        relato.setData(LocalDate.now());
        relato.setUsuarioAnonimo(anonimo);

        relato.setCategoria(CategoriaRelato.valueOf(categoria.toUpperCase()));
        relato.setStatus(StatusRelato.PENDENTE);

        Aluno autor = new Aluno();
        autor.setIdPessoa(idAutor);
        relato.setAutor(autor);

        dao.criarRelato(relato);
    }

    public List<Relato> mostrarRelatos() {
        return dao.mostrarRelatos();
    }

    public void atualizarRelato(int idRelato, String titulo, String descricao, String local, boolean anonimo, String categoria, String status) {
        Relato relato = new Relato();
        relato.setIdRelato(idRelato);
        relato.setTitulo(titulo);
        relato.setDescricao(descricao);
        relato.setLocal(local);
        relato.setData(LocalDate.now());
        relato.setUsuarioAnonimo(anonimo);
        relato.setCategoria(CategoriaRelato.valueOf(categoria.toUpperCase()));
        relato.setStatus(StatusRelato.valueOf(status.toUpperCase()));

        dao.atualizarRelato(relato);
    }

    public void deletarRelato(int idRelato) {
        dao.deletarRelato(idRelato);
    }

    public void analisarRelato(int idRelato, String novoStatus) {
        dao.analisarRelato(idRelato, novoStatus.toUpperCase());
    }

    public List<Relato> listarRelatosDoAluno(int idAutor) {
        return dao.listarRelatosDoAluno(idAutor);
    }
}
