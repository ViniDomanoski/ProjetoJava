package service;

import model.*;
import repository.PedidoVendaRepository;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class PedidoVendaService {
    private PedidoVendaRepository pedidoRepository = new PedidoVendaRepository();
    private PessoaService pessoaService;
    private ProdutoService produtoService;
    private final String ARQUIVO_PEDIDOS = "pedidos.txt";
    private final String ARQUIVO_LOG = "log.txt"; // Reutilizar o log

    public PedidoVendaService(PessoaService pessoaService, ProdutoService produtoService) {
        this.pessoaService = pessoaService;
        this.produtoService = produtoService;
        carregarPedidosDoArquivo();
    }

    private void registrarLog(String mensagem) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO_LOG, true))) {
            writer.write(mensagem);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Erro ao registrar log: " + e.getMessage());
        }
    }

    private int lerInteiro(Scanner sc, String prompt, boolean allowZeroAndNegative) {
        int valor = 0;
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine();
            try {
                valor = Integer.parseInt(input);
                if (!allowZeroAndNegative && valor <= 0) {
                     System.out.println("Entrada inválida. O valor deve ser um número inteiro positivo.");
                     continue;
                }
                // Se allowZeroAndNegative for true, qualquer inteiro é válido.
                // Se for false, já foi tratado acima (valor <=0).
                break;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor, digite um número inteiro válido.");
            }
        }
        return valor;
    }

    public boolean existeNumeroPedido(int numero) {
        return pedidoRepository.buscarPorNumero(numero) != null;
    }

    public void cadastrarPedidoVenda(Scanner scanner) {
        System.out.println("--- Cadastro de Pedido de Venda ---");

        int numeroPedido;
        while (true) {
            numeroPedido = lerInteiro(scanner, "Número do Pedido: ", false);
            if (existeNumeroPedido(numeroPedido)) {
                System.out.println("Já existe um pedido com este número. Tente outro.");
            } else {
                break;
            }
        }

        Pessoa cliente = null;
        while (cliente == null) {
            int codigoCliente = lerInteiro(scanner, "Código do Cliente: ", false);
            cliente = pessoaService.buscarPorCodigo(codigoCliente);
            if (cliente == null) {
                System.out.println("Cliente não encontrado com o código " + codigoCliente + ".");
            } else if (cliente.getTipoPessoa() != TipoPessoa.CLIENTE && cliente.getTipoPessoa() != TipoPessoa.AMBOS) {
                System.out.println("A pessoa '" + cliente.getNome() + "' não é um cliente válido (Tipo: " + cliente.getTipoPessoa() + ").");
                cliente = null; 
            } else {
                System.out.println("Cliente selecionado: " + cliente.getNome());
            }
            if (cliente == null) {
                System.out.print("Deseja tentar outro código de cliente? (S/N): ");
                if (!scanner.nextLine().trim().equalsIgnoreCase("S")) {
                    System.out.println("Cadastro de pedido cancelado.");
                    return;
                }
            }
        }

        Endereco enderecoEntrega = null;
        List<Endereco> enderecosCliente = cliente.getEnderecos();
        if (enderecosCliente.isEmpty()) {
            System.out.println("O cliente '" + cliente.getNome() + "' não possui endereços cadastrados.");
            System.out.println("Por favor, cadastre um endereço para o cliente e tente novamente ou prossiga sem endereço de entrega (não recomendado).");
            System.out.print("Deseja prosseguir sem endereço de entrega? (S/N): ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("S")) {
                 System.out.println("Cadastro de pedido cancelado.");
                 return;
            }
        } else if (enderecosCliente.size() == 1) {
            enderecoEntrega = enderecosCliente.get(0);
            System.out.println("Endereço de entrega selecionado automaticamente: " + enderecoEntrega.toString());
        } else {
            System.out.println("Selecione o endereço de entrega para o cliente '" + cliente.getNome() + "':");
            for (int i = 0; i < enderecosCliente.size(); i++) {
                System.out.println((i + 1) + ". " + enderecosCliente.get(i).toString());
            }
            System.out.println((enderecosCliente.size() + 1) + ". Nenhum (continuar sem endereço de entrega específico)");
            int escolhaEndereco = -1;
            while (escolhaEndereco < 1 || escolhaEndereco > enderecosCliente.size() + 1) {
                escolhaEndereco = lerInteiro(scanner, "Escolha o número do endereço (1-" + (enderecosCliente.size() + 1) + "): ", false);
                if (escolhaEndereco < 1 || escolhaEndereco > enderecosCliente.size() + 1) {
                    System.out.println("Opção inválida.");
                }
            }
            if (escolhaEndereco <= enderecosCliente.size()) {
                enderecoEntrega = enderecosCliente.get(escolhaEndereco - 1);
                System.out.println("Endereço de entrega selecionado: " + enderecoEntrega.toString());
            } else {
                System.out.println("Pedido prosseguirá sem endereço de entrega específico selecionado.");
            }
        }

        PedidoVenda novoPedido = new PedidoVenda(numeroPedido, cliente, enderecoEntrega);

        System.out.println("--- Adicionar Itens ao Pedido ---");
        String adicionarMaisItens;
        do {
            Produto produto = null;
            int codigoProduto;
            while (produto == null) {
                codigoProduto = lerInteiro(scanner, "Código do Produto: ", false);
                produto = produtoService.buscarPorCodigo(codigoProduto); 
                if (produto == null) {
                    System.out.println("Produto não encontrado com o código " + codigoProduto + ".");
                    System.out.print("Deseja tentar outro código de produto? (S/N): ");
                    if (!scanner.nextLine().trim().equalsIgnoreCase("S")) {
                        break; 
                    }
                } else {
                     System.out.println("Produto selecionado: " + produto.getDescricao() + " (Preço: R$" + produto.getPrecoVenda() + ")");
                }
            }

            if (produto == null) { 
                System.out.print("Continuar adicionando outros itens? (S/N): ");
                adicionarMaisItens = scanner.nextLine().trim();
                if (!adicionarMaisItens.equalsIgnoreCase("S")) break;
                else continue;
            }

            int quantidade = lerInteiro(scanner, "Quantidade: ", false);

            ItemPedido itemPedido = new ItemPedido(produto, quantidade);
            novoPedido.adicionarItem(itemPedido);
            System.out.println("Item adicionado: " + itemPedido.toString());
            System.out.println("Subtotal do pedido atual: R$" + String.format("%.2f", novoPedido.getMontanteTotal()));

            System.out.print("Deseja adicionar mais itens? (S/N): ");
            adicionarMaisItens = scanner.nextLine().trim();
        } while (adicionarMaisItens.equalsIgnoreCase("S"));

        if (novoPedido.getItens().isEmpty()) {
            System.out.println("Nenhum item foi adicionado ao pedido. Cadastro cancelado.");
            return;
        }

        novoPedido.recalcularMontanteTotal(); 
        pedidoRepository.adicionar(novoPedido);
        salvarPedidosNoArquivo();
        System.out.println("--- Pedido de Venda Cadastrado com Sucesso ---");
        System.out.println(novoPedido.toString());
        registrarLog("Cadastrado Pedido de Venda: " + novoPedido.getNumeroPedido() + " Cliente: " + cliente.getCodigo() + " Total: " + novoPedido.getMontanteTotal());
    }

    public void listarPedidosVenda() {
        System.out.println("\n--- Lista de Pedidos de Venda Cadastrados ---");
        List<PedidoVenda> pedidos = pedidoRepository.listar();
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido de venda cadastrado.");
        } else {
            for (PedidoVenda pedido : pedidos) {
                System.out.println("------------------------------------");
                System.out.println(pedido.toString()); 
            }
        }
        System.out.println("------------------------------------\n");
    }

    public void atualizarPedidoVenda(Scanner scanner) {
        System.out.println("--- Atualização de Pedido de Venda ---");
        int numeroPedido = lerInteiro(scanner, "Informe o número do pedido a atualizar: ", false);
        PedidoVenda pedido = pedidoRepository.buscarPorNumero(numeroPedido);

        if (pedido == null) {
            System.out.println("Pedido de venda não encontrado.");
            return;
        }

        System.out.println("Pedido encontrado. Dados atuais:");
        System.out.println(pedido.toString());
        System.out.println("------------------------------------");
        System.out.println("O que você deseja atualizar?");
        System.out.println("1. Cliente");
        System.out.println("2. Endereço de Entrega");
        System.out.println("3. Itens do Pedido (Adicionar/Remover/Modificar Quantidade)");
        System.out.println("0. Cancelar Atualização");
        System.out.print("Escolha uma opção: ");
        String opcao = scanner.nextLine();

        boolean modificado = false;

        switch (opcao) {
            case "1":
                Pessoa novoCliente = null;
                while (novoCliente == null) {
                    int codigoNovoCliente = lerInteiro(scanner, "Novo Código do Cliente (atual: " + pedido.getCliente().getCodigo() + "): ", false);
                    novoCliente = pessoaService.buscarPorCodigo(codigoNovoCliente);
                    if (novoCliente == null) {
                        System.out.println("Cliente não encontrado.");
                    } else if (novoCliente.getTipoPessoa() != TipoPessoa.CLIENTE && novoCliente.getTipoPessoa() != TipoPessoa.AMBOS) {
                        System.out.println("A pessoa '" + novoCliente.getNome() + "' não é um cliente válido.");
                        novoCliente = null;
                    } else {
                        pedido.setCliente(novoCliente);
                        System.out.println("Cliente alterado para: " + novoCliente.getNome());
                        System.out.println("ATENÇÃO: O endereço de entrega pode precisar ser atualizado devido à mudança de cliente.");
                        pedido.setEnderecoEntrega(null); 
                        modificado = true;
                    }
                     if (novoCliente == null) {
                        System.out.print("Deseja tentar outro código de cliente? (S/N): ");
                        if (!scanner.nextLine().trim().equalsIgnoreCase("S")) break;
                    }
                }
                if (pedido.getCliente() != null && pedido.getEnderecoEntrega() == null && modificado) { // Apenas se o cliente foi realmente mudado
                     System.out.println("Selecionando novo endereço de entrega para o cliente " + pedido.getCliente().getNome() + ":");
                     List<Endereco> enderecosNovoCliente = pedido.getCliente().getEnderecos();
                     if (enderecosNovoCliente.isEmpty()) {
                         System.out.println("O novo cliente não possui endereços. O pedido ficará sem endereço de entrega específico.");
                     } else if (enderecosNovoCliente.size() == 1) {
                         pedido.setEnderecoEntrega(enderecosNovoCliente.get(0));
                         System.out.println("Novo endereço de entrega selecionado: " + pedido.getEnderecoEntrega().toString());
                     } else {
                         for (int i = 0; i < enderecosNovoCliente.size(); i++) {
                             System.out.println((i + 1) + ". " + enderecosNovoCliente.get(i).toString());
                         }
                         int escolhaEnd = -1;
                         while (escolhaEnd < 1 || escolhaEnd > enderecosNovoCliente.size()) {
                             escolhaEnd = lerInteiro(scanner, "Escolha o número do endereço: ", false);
                         }
                         pedido.setEnderecoEntrega(enderecosNovoCliente.get(escolhaEnd - 1));
                         System.out.println("Novo endereço de entrega selecionado: " + pedido.getEnderecoEntrega().toString());
                     }
                }
                break;
            case "2":
                if (pedido.getCliente() == null) {
                    System.out.println("Não há cliente associado a este pedido para selecionar um endereço.");
                    break;
                }
                List<Endereco> enderecosDoClienteAtual = pedido.getCliente().getEnderecos();
                if (enderecosDoClienteAtual.isEmpty()) {
                    System.out.println("O cliente atual não possui endereços cadastrados.");
                    break;
                }
                System.out.println("Selecione o novo endereço de entrega para o cliente '" + pedido.getCliente().getNome() + "':");
                for (int i = 0; i < enderecosDoClienteAtual.size(); i++) {
                    System.out.println((i + 1) + ". " + enderecosDoClienteAtual.get(i).toString());
                }
                int escolhaNovoEndereco = -1;
                while (escolhaNovoEndereco < 1 || escolhaNovoEndereco > enderecosDoClienteAtual.size()) {
                    escolhaNovoEndereco = lerInteiro(scanner, "Escolha o número do endereço (1-" + enderecosDoClienteAtual.size() + "): ", false);
                }
                pedido.setEnderecoEntrega(enderecosDoClienteAtual.get(escolhaNovoEndereco - 1));
                System.out.println("Endereço de entrega alterado para: " + pedido.getEnderecoEntrega().toString());
                modificado = true;
                break;
            case "3":
                modificado = gerenciarItensPedido(scanner, pedido);
                break;
            case "0":
                System.out.println("Atualização cancelada.");
                return;
            default:
                System.out.println("Opção inválida.");
                return;
        }

        if (modificado) {
            pedido.recalcularMontanteTotal();
            if (pedidoRepository.atualizar(pedido)) {
                salvarPedidosNoArquivo();
                System.out.println("Pedido de venda atualizado com sucesso!");
                registrarLog("Atualizado Pedido de Venda: " + pedido.getNumeroPedido());
            } else {
                System.out.println("Falha ao atualizar o pedido de venda (repositório).");
            }
        } else {
            System.out.println("Nenhuma alteração realizada no pedido.");
        }
    }

    private boolean gerenciarItensPedido(Scanner scanner, PedidoVenda pedido) {
        boolean alterado = false;
        while (true) {
            System.out.println("\n--- Gerenciar Itens do Pedido Nº " + pedido.getNumeroPedido() + " ---");
            System.out.println("Montante Atual: R$" + String.format("%.2f", pedido.getMontanteTotal()));
            List<ItemPedido> itensAtuais = pedido.getItens();
            if (!itensAtuais.isEmpty()) {
                System.out.println("Itens atuais:");
                for (int i = 0; i < itensAtuais.size(); i++) {
                    System.out.println((i + 1) + ". " + itensAtuais.get(i).toString());
                }
            } else {
                System.out.println("Nenhum item no pedido.");
            }
            System.out.println("\nOpções de Gerenciamento de Itens:");
            System.out.println("A. Adicionar novo item");
            System.out.println("R. Remover item existente");
            System.out.println("M. Modificar quantidade de item existente");
            System.out.println("F. Finalizar gerenciamento de itens");
            System.out.print("Escolha uma opção: ");
            String acaoItem = scanner.nextLine().trim().toUpperCase();

            switch (acaoItem) {
                case "A":
                    Produto produtoAdd = null;
                    int codProdAdd;
                    while(produtoAdd == null) {
                        codProdAdd = lerInteiro(scanner, "Código do Produto a adicionar: ", false);
                        produtoAdd = produtoService.buscarPorCodigo(codProdAdd);
                        if (produtoAdd == null) System.out.println("Produto não encontrado.");
                        else System.out.println("Produto: " + produtoAdd.getDescricao());
                         if (produtoAdd == null) {
                            System.out.print("Tentar outro código? (S/N): ");
                            if (!scanner.nextLine().trim().equalsIgnoreCase("S")) break;
                        }
                    }
                    if (produtoAdd != null) {
                        int qtdAdd = lerInteiro(scanner, "Quantidade: ", false);
                        ItemPedido novoItem = new ItemPedido(produtoAdd, qtdAdd);
                        pedido.adicionarItem(novoItem);
                        System.out.println("Item adicionado: " + novoItem.toString());
                        alterado = true;
                    }
                    break;
                case "R":
                    if (itensAtuais.isEmpty()) {
                        System.out.println("Não há itens para remover.");
                        break;
                    }
                    int itemIdxRemover = lerInteiro(scanner, "Número do item a remover (1-" + itensAtuais.size() + "): ", false);
                    if (itemIdxRemover >= 1 && itemIdxRemover <= itensAtuais.size()) {
                        ItemPedido itemRemovido = itensAtuais.get(itemIdxRemover - 1);
                        pedido.removerItem(itemRemovido);
                        System.out.println("Item removido: " + itemRemovido.getProduto().getDescricao());
                        alterado = true;
                    } else {
                        System.out.println("Número de item inválido.");
                    }
                    break;
                case "M":
                    if (itensAtuais.isEmpty()) {
                        System.out.println("Não há itens para modificar.");
                        break;
                    }
                    int itemIdxMod = lerInteiro(scanner, "Número do item a modificar (1-" + itensAtuais.size() + "): ", false);
                    if (itemIdxMod >= 1 && itemIdxMod <= itensAtuais.size()) {
                        ItemPedido itemMod = itensAtuais.get(itemIdxMod - 1);
                        System.out.println("Modificando item: " + itemMod.getProduto().getDescricao() + " (Qtd atual: " + itemMod.getQuantidade() + ")");
                        int novaQtd = lerInteiro(scanner, "Nova quantidade: ", false);
                        itemMod.setQuantidade(novaQtd); 
                        System.out.println("Quantidade alterada.");
                        alterado = true;
                    } else {
                        System.out.println("Número de item inválido.");
                    }
                    break;
                case "F":
                    System.out.println("Finalizando gerenciamento de itens.");
                    if(alterado) pedido.recalcularMontanteTotal(); 
                    return alterado;
                default:
                    System.out.println("Opção inválida.");
            }
            if (alterado) pedido.recalcularMontanteTotal(); 
        }
    }

    public void excluirPedidoVenda(Scanner scanner) {
        System.out.println("--- Exclusão de Pedido de Venda ---");
        int numeroPedido = lerInteiro(scanner, "Informe o número do pedido a excluir: ", false);
        PedidoVenda pedido = pedidoRepository.buscarPorNumero(numeroPedido);

        if (pedido == null) {
            System.out.println("Pedido de venda não encontrado.");
            return;
        }

        System.out.println("Pedido selecionado: Nº " + pedido.getNumeroPedido() + ", Cliente: " + pedido.getCliente().getNome());
        System.out.print("Tem certeza que deseja excluir este pedido? (S/N): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("S")) {
            System.out.println("Exclusão cancelada.");
            return;
        }

        if (pedidoRepository.remover(numeroPedido)) {
            salvarPedidosNoArquivo();
            System.out.println("Pedido de venda excluído com sucesso!");
            registrarLog("Excluído Pedido de Venda: " + numeroPedido);
        } else {
            System.out.println("Falha ao excluir o pedido de venda.");
        }
    }

    private void salvarPedidosNoArquivo() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO_PEDIDOS))) {
            for (PedidoVenda pedido : pedidoRepository.listar()) {
                writer.write(pedido.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar pedidos de venda no arquivo: " + e.getMessage());
            registrarLog("ERRO ao salvar pedidos: " + e.getMessage());
        }
    }

    private void carregarPedidosDoArquivo() {
        File arquivo = new File(ARQUIVO_PEDIDOS);
        if (!arquivo.exists()) {
            return;
        }

        List<PedidoVenda> pedidosCarregados = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(ARQUIVO_PEDIDOS))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.trim().isEmpty()) continue;
                try {
                    String[] partesPrincipais = linha.split(";", 4); 
                    if (partesPrincipais.length < 3) { 
                        System.err.println("Linha de pedido malformada (partes principais insuficientes): " + linha);
                        continue;
                    }

                    int numeroPedido = Integer.parseInt(partesPrincipais[0]);
                    int codigoCliente = Integer.parseInt(partesPrincipais[1]);
                    Pessoa cliente = pessoaService.buscarPorCodigo(codigoCliente);
                    if (cliente == null) {
                        System.err.println("Cliente com código " + codigoCliente + " não encontrado para o pedido " + numeroPedido + ". Pedido ignorado.");
                        registrarLog("ERRO ao carregar pedido " + numeroPedido + ": Cliente " + codigoCliente + " não encontrado.");
                        continue;
                    }

                    Endereco enderecoEntrega = Endereco.fromFileString(partesPrincipais[2]);
                    // Se fromFileString retorna null (ex: para "null" string), enderecoEntrega será null.
                    
                    PedidoVenda pedido = new PedidoVenda(numeroPedido, cliente, enderecoEntrega);

                    if (partesPrincipais.length > 3 && partesPrincipais[3] != null && !partesPrincipais[3].trim().isEmpty()) {
                        String[] itensStr = partesPrincipais[3].split("\\|");
                        for (String itemStr : itensStr) {
                            if (itemStr.trim().isEmpty()) continue;
                            String[] itemParts = itemStr.split(";");
                            if (itemParts.length < 3) {
                                System.err.println("Item malformado no pedido " + numeroPedido + ": " + itemStr);
                                continue;
                            }
                            int codProduto = Integer.parseInt(itemParts[0]);
                            Produto produto = produtoService.buscarPorCodigo(codProduto);
                            if (produto == null) {
                                System.err.println("Produto com código " + codProduto + " não encontrado para item do pedido " + numeroPedido + ". Item ignorado.");
                                registrarLog("ERRO ao carregar item para pedido " + numeroPedido + ": Produto " + codProduto + " não encontrado.");
                                continue;
                            }
                            int quantidade = Integer.parseInt(itemParts[1]);
                            double precoUnitarioSalvo = Double.parseDouble(itemParts[2]);

                            ItemPedido itemCarregado = new ItemPedido(produto, quantidade, precoUnitarioSalvo);
                            pedido.adicionarItem(itemCarregado); 
                        }
                    }
                    pedido.recalcularMontanteTotal(); 
                    pedidosCarregados.add(pedido);

                } catch (NumberFormatException e) {
                    System.err.println("Erro de formato numérico ao ler pedido da linha: '" + linha + "'. Pedido ignorado. Erro: " + e.getMessage());
                    registrarLog("ERRO ao carregar pedido (formato numérico): " + linha);
                } catch (Exception e) {
                    System.err.println("Erro genérico ao ler pedido da linha: '" + linha + "'. Pedido ignorado. Erro: " + e.getMessage());
                    registrarLog("ERRO ao carregar pedido (genérico): " + linha + " - " + e.getMessage());
                }
            }
            pedidoRepository.sobrescrever(pedidosCarregados);
        } catch (IOException e) {
            System.err.println("Erro ao carregar pedidos de venda do arquivo: " + e.getMessage());
            registrarLog("ERRO FATAL ao carregar arquivo de pedidos: " + e.getMessage());
        }
    }
}