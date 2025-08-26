package model;

import java.util.ArrayList;
import java.util.List;

public class Pessoa {
    private int codigo;
    private String nome;
    private TipoPessoa tipoPessoa;
    private List<Endereco> enderecos = new ArrayList<>();

    public Pessoa(int codigo, String nome, TipoPessoa tipoPessoa) {
        this.codigo = codigo;
        this.nome = nome;
        this.tipoPessoa = tipoPessoa;
    }

    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public TipoPessoa getTipoPessoa() { return tipoPessoa; }
    public List<Endereco> getEnderecos() { return enderecos; }

    public void setCodigo(int codigo) { this.codigo = codigo; }
    public void setNome(String nome) { this.nome = nome; }
    public void setTipoPessoa(TipoPessoa tipoPessoa) { this.tipoPessoa = tipoPessoa; }
    // Não precisamos de setEnderecos, gerenciamos pela lista:
    public void adicionarEndereco(Endereco endereco) {
        if (endereco != null) {
            this.enderecos.add(endereco);
        }
    }
    public void removerEndereco(Endereco endereco) {
        this.enderecos.remove(endereco);
    }
    public void limparEnderecos() {
        this.enderecos.clear();
    }


    // Adaptação para salvar/carregar UM endereço no arquivo pessoas.txt
    // Formato: codigo;nome;tipoPessoa;[dados_do_primeiro_endereco_ou_vazio]
    @Override
    public String toString() {
        String enderecoStr = "";
        if (!enderecos.isEmpty() && enderecos.get(0) != null) {
            enderecoStr = enderecos.get(0).toFileString();
        }
        return codigo + ";" + nome + ";" + tipoPessoa + ";" + enderecoStr;
    }

    public static Pessoa fromString(String linha) {
        String[] partes = linha.split(";", -1); // -1 para incluir campos vazios no final
        Pessoa pessoa = new Pessoa(Integer.parseInt(partes[0]), partes[1], TipoPessoa.fromString(partes[2]));
        if (partes.length > 3 && partes[3] != null && !partes[3].isEmpty()) {
            Endereco endereco = Endereco.fromFileString(partes[3]);
            if (endereco != null) {
                pessoa.adicionarEndereco(endereco);
            }
        }
        return pessoa;
    }
}