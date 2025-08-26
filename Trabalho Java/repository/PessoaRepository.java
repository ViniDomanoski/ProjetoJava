package repository;

import java.util.ArrayList;
import java.util.List;
import model.Pessoa;

public class PessoaRepository {
    private List<Pessoa> pessoas = new ArrayList<>();

    public void adicionar(Pessoa pessoa) {
        pessoas.add(pessoa);
    }

    public List<Pessoa> listar() {
        return new ArrayList<>(pessoas); // Retorna cópia para proteger a lista interna
    }

    public Pessoa buscarPorCodigo(int codigo) {
        for (Pessoa p : pessoas) {
            if (p.getCodigo() == codigo) return p;
        }
        return null;
    }

    // Método para carregar dados do arquivo
    public void sobrescrever(List<Pessoa> novasPessoas) {
        this.pessoas = new ArrayList<>(novasPessoas);
    }

    public boolean remover(int codigo) {
        Pessoa pessoaParaRemover = buscarPorCodigo(codigo);
        if (pessoaParaRemover != null) {
            return pessoas.remove(pessoaParaRemover);
        }
        return false;
    }

    public boolean atualizar(Pessoa pessoaAtualizada) {
        for (int i = 0; i < pessoas.size(); i++) {
            if (pessoas.get(i).getCodigo() == pessoaAtualizada.getCodigo()) {
                pessoas.set(i, pessoaAtualizada);
                return true;
            }
        }
        return false; // Pessoa não encontrada para atualizar
    }
}