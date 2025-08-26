package model;

public class Endereco {
    private String cep;
    private String logradouro;
    private String numero;
    private String complemento;
    private String tipoEndereco; // Ex: Residencial, Comercial, Cobrança

    public Endereco(String cep, String logradouro, String numero, String complemento, String tipoEndereco) {
        this.cep = cep;
        this.logradouro = logradouro;
        this.numero = numero;
        this.complemento = complemento;
        this.tipoEndereco = tipoEndereco;
    }

    // Getters
    public String getCep() { return cep; }
    public String getLogradouro() { return logradouro; }
    public String getNumero() { return numero; }
    public String getComplemento() { return complemento; }
    public String getTipoEndereco() { return tipoEndereco; }

    // Setters
    public void setCep(String cep) { this.cep = cep; }
    public void setLogradouro(String logradouro) { this.logradouro = logradouro; }
    public void setNumero(String numero) { this.numero = numero; }
    public void setComplemento(String complemento) { this.complemento = complemento; }
    public void setTipoEndereco(String tipoEndereco) { this.tipoEndereco = tipoEndereco; }

    @Override
    public String toString() {
        return "  Endereço (" + tipoEndereco + "): " + logradouro + ", " + numero +
               (complemento != null && !complemento.isEmpty() ? " - " + complemento : "") +
               " - CEP: " + cep;
    }

    // Para salvar e carregar do arquivo (formato simples)
    public String toFileString() {
        return cep + "|" + logradouro + "|" + numero + "|" + (complemento != null ? complemento : "") + "|" + tipoEndereco;
    }

    public static Endereco fromFileString(String fileString) {
        if (fileString == null || fileString.isEmpty() || fileString.equals("null")) { // Checa por string "null" ou vazia
            return null;
        }
        String[] parts = fileString.split("\\|"); // Regex para o pipe "|"
        if (parts.length < 5) return null; // Evita erro se a string estiver malformada
        // Atribui "" para complemento se não existir na string
        String complemento = (parts.length > 3 && parts[3] != null && !parts[3].isEmpty()) ? parts[3] : "";
        return new Endereco(parts[0], parts[1], parts[2], complemento, parts[4]);
    }
}