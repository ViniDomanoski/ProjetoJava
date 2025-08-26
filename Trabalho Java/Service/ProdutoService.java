package service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.InputMismatchException; // Para referência
import java.util.List; // Import List
import java.util.Scanner;
import model.Pessoa;
import model.Produto;
import model.TipoPessoa;
import repository.ProdutoRepository;

public class ProdutoService {
    private ProdutoRepository repository = new ProdutoRepository();
    private PessoaService pessoaService; // Para validar fornecedor

    public ProdutoService(PessoaService pessoaService) {
        this.pessoaService = pessoaService;
        // Se produtos também fossem salvos em arquivo, aqui seria o local para carregar
    }

    private void registrarLog(String mensagem) {
        // ... (sem alteração)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("log.txt", true))) {
            writer.write(mensagem);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Erro ao registrar log: " + e.getMessage());
        }
    }
    
    // Métodos auxiliares de leitura (podem ser movidos para uma classe Utilitarios se usados em muitos lugares)
    private int lerInteiro(Scanner sc, String prompt) {
        int valor = 0;
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine();
            try {
                valor = Integer.parseInt(input);
                 if (valor <= 0) { // Códigos devem ser positivos
                     System.out.println("Entrada inválida. O código deve ser um número inteiro positivo.");
                     continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor, digite um número inteiro válido.");
            }
        }
        return valor;
    }

    private double lerDouble(Scanner sc, String prompt) {
        double valor = 0.0;
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine();
            try {
                valor = Double.parseDouble(input.replace(",", ".")); // Substitui vírgula por ponto
                if (valor < 0) { // Preços e custos não devem ser negativos
                    System.out.println("Entrada inválida. O valor não pode ser negativo.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor, digite um número decimal válido (ex: 10.50).");
            }
        }
        return valor;
    }
    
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


    public void cadastrarProduto(Scanner scanner) {
        System.out.println("--- Cadastro de Produto ---");
        int codigo = lerInteiro(scanner, "Código do produto: ");
        // Adicionar verificação se código do produto já existe, se necessário
        // if (repository.buscarPorCodigo(codigo) != null) { /* ... produto já existe ... */ }

        String descricao = lerStringNaoVazia(scanner, "Descrição: ");
        // Validação adicional para descrição, se não pode ser só números:
        if (descricao.matches("\\d+")) {
            System.out.println("Descrição parece conter apenas números. Isso está correto? (S/N)");
            if (!scanner.nextLine().trim().equalsIgnoreCase("S")) {
                System.out.println("Cadastro cancelado.");
                return; // Ou volta para pedir a descrição
            }
        }

        double custo = lerDouble(scanner, "Custo (R$): ");
        double precoVenda = lerDouble(scanner, "Preço de venda (R$): ");

        if (precoVenda < custo) {
            System.out.println("Atenção: Preço de venda é menor que o custo. Deseja continuar? (S/N)");
            if (!scanner.nextLine().trim().equalsIgnoreCase("S")) {
                System.out.println("Cadastro de produto cancelado.");
                return;
            }
        }

        int codFornecedor;
        Pessoa fornecedor;
        while (true) {
            codFornecedor = lerInteiro(scanner, "Código do fornecedor: ");
            fornecedor = pessoaService.buscarPorCodigo(codFornecedor);
            if (fornecedor != null && (fornecedor.getTipoPessoa() == TipoPessoa.FORNECEDOR || fornecedor.getTipoPessoa() == TipoPessoa.AMBOS)) {
                System.out.println("Fornecedor encontrado: " + fornecedor.getNome());
                break;
            } else if (fornecedor != null) {
                System.out.println("A pessoa encontrada ("+fornecedor.getNome()+") não é um fornecedor válido (Tipo: "+fornecedor.getTipoPessoa()+").");
            }
            else {
                System.out.println("Fornecedor não encontrado com este código.");
            }
            System.out.print("Deseja tentar outro código de fornecedor? (S/N): ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("S")) {
                System.out.println("Cadastro de produto cancelado devido à falta de fornecedor válido.");
                return;
            }
        }

        Produto produto = new Produto(codigo, descricao, custo, precoVenda, codFornecedor);
        repository.adicionar(produto); // Assumindo que ProdutoRepository tem `adicionar`
        System.out.println("Produto cadastrado com sucesso!");
        registrarLog("Cadastrado produto: " + codigo + ";" + descricao + ";" + custo + ";" + precoVenda + ";" + codFornecedor);
        salvarProdutosNoArquivo();
    }

    public void listarProdutos() {
        System.out.println("\n--- Lista de Produtos Cadastrados ---");
        List<Produto> produtos = repository.listar(); // Assumindo que ProdutoRepository tem `listar`
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
        } else {
            for (Produto p : produtos) {
                System.out.println("------------------------------------");
                System.out.println(p.toString()); // Usa o toString() do Produto
                Pessoa fornecedor = pessoaService.buscarPorCodigo(p.getCodigoFornecedor());
                if (fornecedor != null) {
                    System.out.println("  Fornecedor: " + fornecedor.getNome() + " (Cod: " + fornecedor.getCodigo() + ")");
                } else {
                    System.out.println("  Fornecedor não encontrado (Cod: " + p.getCodigoFornecedor() + ")");
                }
            }
        }
        System.out.println("------------------------------------\n");
    }

    public void atualizarProduto(Scanner scanner) {
        System.out.println("--- Atualização de Produto ---");
        int codigo = lerInteiro(scanner, "Informe o código do produto a atualizar: ");
        Produto produto = repository.buscarPorCodigo(codigo); // Assumindo que ProdutoRepository tem `buscarPorCodigo`

        if (produto == null) {
            System.out.println("Produto não encontrado.");
            return;
        }

        System.out.println("Dados atuais: " + produto.toString());
        System.out.print("Nova descrição (atual: '" + produto.getDescricao() + "', deixe em branco para não alterar): ");
        String novaDescricao = scanner.nextLine().trim();
        if (!novaDescricao.isEmpty()) {
             if (novaDescricao.matches("\\d+")) { // Se for apenas números
                System.out.println("Descrição parece conter apenas números. Isso está correto? (S/N)");
                if (scanner.nextLine().trim().equalsIgnoreCase("S")) {
                     produto.setDescricao(novaDescricao);
                } else {
                    System.out.println("Descrição mantida como: '" + produto.getDescricao() + "'");
                }
            } else {
                produto.setDescricao(novaDescricao);
            }
        }


        System.out.print("Novo custo (R$) (atual: " + produto.getCusto() + ", deixe em branco para não alterar): ");
        String novoCustoStr = scanner.nextLine().trim();
        if (!novoCustoStr.isEmpty()) {
            try {
                double novoCusto = Double.parseDouble(novoCustoStr.replace(",","."));
                if (novoCusto < 0) {
                    System.out.println("Custo não pode ser negativo. Mantendo valor anterior.");
                } else {
                    produto.setCusto(novoCusto);
                }
            } catch (NumberFormatException e) {
                System.out.println("Valor de custo inválido. Mantendo valor anterior.");
            }
        }
        
        System.out.print("Novo preço de venda (R$) (atual: " + produto.getPrecoVenda() + ", deixe em branco para não alterar): ");
        String novoPrecoVendaStr = scanner.nextLine().trim();
         if (!novoPrecoVendaStr.isEmpty()) {
            try {
                double novoPrecoVenda = Double.parseDouble(novoPrecoVendaStr.replace(",","."));
                 if (novoPrecoVenda < 0) {
                    System.out.println("Preço de venda não pode ser negativo. Mantendo valor anterior.");
                } else {
                    produto.setPrecoVenda(novoPrecoVenda);
                }
            } catch (NumberFormatException e) {
                System.out.println("Valor de preço de venda inválido. Mantendo valor anterior.");
            }
        }

        if (produto.getPrecoVenda() < produto.getCusto()) {
             System.out.println("Atenção: Novo preço de venda é menor que o novo custo. Verifique os valores.");
        }

        System.out.print("Novo código do fornecedor (atual: " + produto.getCodigoFornecedor() + ", deixe em branco para não alterar): ");
        String novoCodFornecedorStr = scanner.nextLine().trim();
        if (!novoCodFornecedorStr.isEmpty()) {
            try {
                int novoCodFornecedor = Integer.parseInt(novoCodFornecedorStr);
                 if (novoCodFornecedor <= 0) {
                    System.out.println("Código do fornecedor deve ser positivo. Mantendo anterior.");
                } else {
                    Pessoa novoFornecedor = pessoaService.buscarPorCodigo(novoCodFornecedor);
                    if (novoFornecedor != null && (novoFornecedor.getTipoPessoa() == TipoPessoa.FORNECEDOR || novoFornecedor.getTipoPessoa() == TipoPessoa.AMBOS)) {
                        produto.setCodigoFornecedor(novoCodFornecedor);
                         System.out.println("Fornecedor alterado para: " + novoFornecedor.getNome());
                    } else if (novoFornecedor != null) {
                         System.out.println("A pessoa encontrada ("+novoFornecedor.getNome()+") não é um fornecedor válido. Código do fornecedor mantido.");
                    }
                    else {
                        System.out.println("Nenhum fornecedor encontrado com o novo código. Código do fornecedor mantido.");
                    }
                }
            } catch (NumberFormatException e) {
                System.out.println("Código do fornecedor inválido. Mantendo anterior.");
            }
        }
        
        // Assumindo que ProdutoRepository tem `atualizar`
        // if (repository.atualizar(produto)) { ... }
        System.out.println("Produto atualizado (simulado - implementar persistência e repository.atualizar).");
        registrarLog("Atualizado produto: " + produto.getCodigo() + ";" + produto.getDescricao() + ";" + produto.getCusto() + ";" + produto.getPrecoVenda() + ";" + produto.getCodigoFornecedor());
        salvarProdutosNoArquivo();
    }

    public void excluirProduto(Scanner scanner) {
        System.out.println("--- Exclusão de Produto ---");
        int codigo = lerInteiro(scanner, "Informe o código do produto a excluir: ");
        Produto produto = repository.buscarPorCodigo(codigo);

        if (produto == null) {
            System.out.println("Produto não encontrado.");
            return;
        }

        System.out.println("Produto selecionado: " + produto.getDescricao());
        System.out.print("Tem certeza que deseja excluir este produto? (S/N): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("S")) {
            System.out.println("Exclusão cancelada.");
            return;
        }
        
        // Assumindo que ProdutoRepository tem `remover`
        if (repository.remover(codigo)) {
            System.out.println("Produto excluído com sucesso!");
            registrarLog("Excluído produto: " + codigo);
            salvarProdutosNoArquivo();
        } else {
            System.out.println("Produto não encontrado ou não pôde ser excluído.");
        }
    }

    private void salvarProdutosNoArquivo() {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter("produtos.txt"))) {
        for (Produto p : repository.listar()) {
            writer.write(
                p.getCodigo() + ";" +
                p.getDescricao() + ";" +
                p.getCusto() + ";" +
                p.getPrecoVenda() + ";" +
                p.getCodigoFornecedor()
            );
            writer.newLine();
        }
    } catch (IOException e) {
        System.err.println("Erro ao salvar produtos no arquivo: " + e.getMessage());
    }
}
}