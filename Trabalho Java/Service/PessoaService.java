package service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.InputMismatchException; // Embora usemos nextLine e parse, é bom conhecer
import java.util.Scanner;
import model.Endereco;
import model.Pessoa;
import model.TipoPessoa;
import repository.PessoaRepository;

public class PessoaService {
    private PessoaRepository repo = new PessoaRepository();
    private final String ARQUIVO_PESSOAS = "pessoas.txt";
    private final String ARQUIVO_LOG = "log.txt";

    public PessoaService() {
        carregarPessoasDoArquivo();
    }

    private void registrarLog(String mensagem) {
        // ... (sem alteração)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO_LOG, true))) {
            writer.write(mensagem);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Erro ao registrar log: " + e.getMessage());
        }
    }

    public boolean existeCodigo(int codigo) {
        return repo.buscarPorCodigo(codigo) != null;
    }

    // Método auxiliar para ler um inteiro de forma segura
    private int lerInteiro(Scanner sc, String prompt) {
        int valor = 0;
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine();
            try {
                valor = Integer.parseInt(input);
                if (valor <= 0 && (prompt.toLowerCase().contains("código") || prompt.toLowerCase().contains("numero"))) { // Códigos e números de endereço devem ser positivos
                     System.out.println("Entrada inválida. O valor deve ser um número inteiro positivo.");
                     continue;
                }
                break; // Sai do loop se a conversão for bem-sucedida
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor, digite um número inteiro válido.");
            }
        }
        return valor;
    }

    // Método auxiliar para ler uma string que deve conter apenas letras e espaços
    private String lerStringApenasLetras(Scanner sc, String prompt) {
        String valor = "";
        while (true) {
            System.out.print(prompt);
            valor = sc.nextLine();
            if (valor.matches("[A-Za-zÀ-ÿ ]+")) {
                break;
            } else if (valor.trim().isEmpty() && prompt.toLowerCase().contains("(opcional)")) {
                break; // Permite campo opcional vazio
            }
            else {
                System.out.println("Entrada inválida. Por favor, digite apenas letras e espaços.");
            }
        }
        return valor;
    }
    
    // Método auxiliar para ler uma string não vazia
    private String lerStringNaoVazia(Scanner sc, String prompt) {
        String valor = "";
        while (true) {
            System.out.print(prompt);
            valor = sc.nextLine().trim();
            if (!valor.isEmpty()) {
                break;
            } else {
                System.out.println("Entrada inválida. Este campo não pode ser vazio.");
            }
        }
        return valor;
    }


    private Endereco lerDadosEndereco(Scanner sc, boolean isUpdate) {
        System.out.println(isUpdate ? "Digite os novos dados de endereço (pressione ENTER para manter o valor atual, se aplicável):" : "Digite os dados do endereço:");

        String cep = lerStringComRegex(sc, "CEP (formato XXXXXXXX): ", "\\d{8}", "CEP inválido. Formato esperado: XXXXXXXX (apenas números).", isUpdate);
        String logradouro = lerStringNaoVaziaOuAtual(sc, "Logradouro (Rua, Av, etc.): ", isUpdate);
        String numeroStr = lerStringNaoVaziaOuAtual(sc, "Número (ex: 123, S/N, 45A): ", isUpdate);
        System.out.print("Complemento (opcional, pressione ENTER para pular): ");
        String complemento = sc.nextLine().trim();
        String tipoEndereco = lerStringComRegex(sc, "Tipo de Endereço (Residencial, Comercial, etc.): ", "[A-Za-zÀ-ÿ ]+", "Tipo de endereço inválido. Use apenas letras e espaços.", isUpdate);

        if (isUpdate && cep.isEmpty() && logradouro.isEmpty() && numeroStr.isEmpty() && tipoEndereco.isEmpty()) {
            System.out.println("Nenhum dado de endereço fornecido para atualização.");
            return null;
        }

        if (!isUpdate && (cep.isEmpty() || logradouro.isEmpty() || numeroStr.isEmpty() || tipoEndereco.isEmpty())) {
            System.out.println("Dados do endereço incompletos. CEP, Logradouro, Número e Tipo são obrigatórios para cadastro.");
            return null;
        }

        return new Endereco(cep, logradouro, numeroStr, complemento, tipoEndereco);
    }

    // Método auxiliar para ler strings com validação por regex
    private String lerStringComRegex(Scanner sc, String prompt, String regex, String mensagemErro, boolean isUpdate) {
        String valor = "";
        while (true) {
            System.out.print(prompt);
            valor = sc.nextLine().trim();
            if (isUpdate && valor.isEmpty()) break;
            if (valor.matches(regex)) {
                break;
            } else {
                System.out.println(mensagemErro);
            }
        }
        return valor;
    }

    // Método auxiliar para ler strings não vazias ou manter o valor atual
    private String lerStringNaoVaziaOuAtual(Scanner sc, String prompt, boolean isUpdate) {
        String valor = "";
        while (true) {
            System.out.print(prompt);
            valor = sc.nextLine().trim();
            if (isUpdate && valor.isEmpty()) break;
            if (!valor.isEmpty()) {
                break;
            } else {
                System.out.println("Este campo não pode ser vazio.");
            }
        }
        return valor;
    }

    public void cadastrarPessoa(Scanner sc) {
        int codigo = lerInteiro(sc, "Digite o código: ");

        if (existeCodigo(codigo)) {
            System.out.println("Já existe uma pessoa com esse código!");
            return;
        }

        String nome = lerStringApenasLetras(sc, "Digite o nome: ");

        String tipoStr;
        TipoPessoa tipoPessoaObj;
        while (true) {
            System.out.print("Digite o tipo (CLIENTE, FORNECEDOR, AMBOS): ");
            tipoStr = sc.nextLine().toUpperCase();
            try {
                tipoPessoaObj = TipoPessoa.fromString(tipoStr); // valueOf pode lançar IllegalArgumentException
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Tipo inválido! Digite CLIENTE, FORNECEDOR ou AMBOS.");
            }
        }
        
        Pessoa p = new Pessoa(codigo, nome, tipoPessoaObj);

        System.out.print("Deseja adicionar um endereço para esta pessoa? (S/N): ");
        if (sc.nextLine().trim().equalsIgnoreCase("S")) {
            Endereco endereco = lerDadosEndereco(sc, false);
            if (endereco != null) {
                p.adicionarEndereco(endereco);
            }
        }

        repo.adicionar(p);
        salvarPessoasNoArquivo();
        System.out.println("Pessoa cadastrada com sucesso!");
        registrarLog("Cadastrada pessoa: " + p.toString());
    }

    public void atualizarPessoa(Scanner scanner) {
        int codigo = lerInteiro(scanner, "Informe o código da pessoa a atualizar: ");
        Pessoa pessoa = repo.buscarPorCodigo(codigo);

        if (pessoa == null) {
            System.out.println("Pessoa não encontrada.");
            return;
        }

        System.out.println("Dados atuais: " + pessoa.getNome() + " (" + pessoa.getTipoPessoa() + ")");
        System.out.print("Novo nome (deixe em branco para não alterar '" + pessoa.getNome() + "'): ");
        String novoNomeInput = scanner.nextLine();
        if (!novoNomeInput.isEmpty()) {
            if (novoNomeInput.matches("[A-Za-zÀ-ÿ ]+")) {
                pessoa.setNome(novoNomeInput);
            } else {
                System.out.println("Nome inválido, mantendo o original.");
            }
        }

        System.out.print("Novo tipo (CLIENTE, FORNECEDOR, AMBOS - deixe em branco para não alterar '" + pessoa.getTipoPessoa() + "'): ");
        String novoTipoStr = scanner.nextLine().toUpperCase();
        if (!novoTipoStr.isEmpty()) {
            try {
                pessoa.setTipoPessoa(TipoPessoa.fromString(novoTipoStr));
            } catch (IllegalArgumentException e) {
                System.out.println("Tipo inválido, mantendo o original.");
            }
        }

        System.out.println("Endereços atuais:");
        if (pessoa.getEnderecos().isEmpty()) {
            System.out.println("  Nenhum endereço cadastrado.");
        } else {
            // Mostra apenas o primeiro endereço, conforme lógica de persistência atual
             System.out.println("  1. " + pessoa.getEnderecos().get(0).toString());
        }

        System.out.print("Deseja alterar/adicionar o endereço principal? (S/N): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("S")) {
            Endereco enderecoAntigo = pessoa.getEnderecos().isEmpty() ? null : pessoa.getEnderecos().get(0);
            System.out.println("Preencha os dados do novo endereço. Pressione ENTER em um campo para manter o valor atual se disponível.");

            
            System.out.println("Preenchendo novo endereço (ou re-preenchendo o existente):");
            Endereco novoEndereco = lerDadosEndereco(scanner, true); // true indica que é uma atualização

            if (novoEndereco != null) { // Se o usuário forneceu dados válidos para um novo endereço
                pessoa.limparEnderecos(); // Remove o endereço antigo
                pessoa.adicionarEndereco(novoEndereco); // Adiciona o novo
                System.out.println("Endereço atualizado/adicionado.");
            } else {
                 System.out.println("Nenhum novo endereço válido foi fornecido. O endereço anterior foi mantido (se existia).");
                 // Se novoEndereco for null porque o usuário não digitou nada (isUpdate = true)
                 // E havia um endereço antigo, ele permanece pois limparEnderecos só foi chamado se novoEndereco != null
            }
        }

        if (repo.atualizar(pessoa)) {
            salvarPessoasNoArquivo();
            System.out.println("Pessoa atualizada com sucesso!");
            registrarLog("Atualizada pessoa: " + pessoa.toString());
        } else {
            System.out.println("Falha ao atualizar pessoa.");
        }
    }

    public void excluirPessoa(Scanner sc) {
        int codigo = lerInteiro(sc, "Digite o código da pessoa que deseja excluir: ");
        Pessoa pessoaRemovida = repo.buscarPorCodigo(codigo);

        if (pessoaRemovida == null) {
            System.out.println("Pessoa não encontrada.");
            return;
        }
        // Confirmação
        System.out.print("Tem certeza que deseja excluir " + pessoaRemovida.getNome() + "? (S/N): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("S")) {
            System.out.println("Exclusão cancelada.");
            return;
        }

        if (repo.remover(codigo)) {
            salvarPessoasNoArquivo();
            System.out.println("Pessoa excluída com sucesso.");
            registrarLog("Excluída pessoa: " + pessoaRemovida.toString());
        } else {
            // Teoricamente, não deveria chegar aqui se pessoaRemovida não era null
            System.out.println("Erro ao excluir pessoa.");
        }
    }

    public void cadastrarEndereco(Scanner scanner) {
        System.out.print("Informe o código da pessoa para adicionar endereço: ");
        int codigo = Integer.parseInt(scanner.nextLine());
        Pessoa pessoa = repo.buscarPorCodigo(codigo);
        if (pessoa == null) {
            System.out.println("Pessoa não encontrada.");
            return;
        }

        System.out.print("CEP: ");
        String cep = scanner.nextLine();
        System.out.print("Logradouro: ");
        String logradouro = scanner.nextLine();
        System.out.print("Número: ");
        String numero = scanner.nextLine();
        System.out.print("Complemento: ");
        String complemento = scanner.nextLine();
        System.out.print("Tipo de endereço (comercial, residencial, entrega, correspondência, etc): ");
        String tipoEndereco = scanner.nextLine();

        Endereco endereco = new Endereco(cep, logradouro, numero, complemento, tipoEndereco);
        pessoa.adicionarEndereco(endereco);
        salvarPessoasNoArquivo();
        System.out.println("Endereço cadastrado com sucesso!");
        registrarLog("Cadastrado endereço para pessoa: " + pessoa.getCodigo() + " - " + cep + ", " + logradouro + ", " + numero + ", " + complemento + ", " + tipoEndereco);
    }

    // ... listarPessoas, buscarPorCodigo, salvarPessoasNoArquivo, carregarPessoasDoArquivo (sem grandes alterações de validação de input aqui)
    public void listarPessoas() {
        System.out.println("\n--- Lista de Pessoas Cadastradas ---");
        List<Pessoa> pessoas = repo.listar();
        if (pessoas.isEmpty()) {
            System.out.println("Nenhuma pessoa cadastrada.");
        } else {
            for (Pessoa p : pessoas) {
                System.out.println("------------------------------------");
                System.out.println("Código: " + p.getCodigo());
                System.out.println("Nome: " + p.getNome());
                System.out.println("Tipo: " + p.getTipoPessoa());
                if (!p.getEnderecos().isEmpty()) {
                    System.out.println("Endereço Principal:"); // Mostrando apenas o primeiro
                    System.out.println(p.getEnderecos().get(0).toString());
                } else {
                    System.out.println("  Nenhum endereço cadastrado.");
                }
            }
        }
        System.out.println("------------------------------------\n");
    }

    public Pessoa buscarPorCodigo(int codigo) {
        return repo.buscarPorCodigo(codigo);
    }

    private void salvarPessoasNoArquivo() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO_PESSOAS))) {
            for (Pessoa p : repo.listar()) {
                writer.write(p.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar pessoas no arquivo: " + e.getMessage());
        }
    }

    private void carregarPessoasDoArquivo() {
        File arquivo = new File(ARQUIVO_PESSOAS);
        if (!arquivo.exists()) {
            // System.out.println("Arquivo de pessoas não encontrado. Será criado um novo ao salvar.");
            return;
        }

        List<Pessoa> pessoasCarregadas = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(ARQUIVO_PESSOAS))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) continue; 
                try {
                    Pessoa pessoa = Pessoa.fromString(linha);
                    pessoasCarregadas.add(pessoa);
                } catch (Exception e) { // Captura mais genérica para erros de parsing da linha
                    System.err.println("Erro ao ler dados da pessoa da linha: '" + linha + "'. Linha ignorada. Erro: " + e.getMessage());
                }
            }
            repo.sobrescrever(pessoasCarregadas);
            // System.out.println(pessoasCarregadas.size() + " pessoa(s) carregada(s) do arquivo.");
        } catch (IOException e) {
            System.err.println("Erro ao carregar pessoas do arquivo: " + e.getMessage());
        }
    }
}