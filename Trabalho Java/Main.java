//Para rodar o programa:
//javac -d bin -sourcepath . (Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
//java -cp bin Main

import java.util.Scanner;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import service.PessoaService;
import service.PedidoVendaService;
import service.ProdutoService;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        PessoaService pessoaService = new PessoaService(); // Agora carrega os dados no construtor
        ProdutoService produtoService = new ProdutoService(pessoaService); // Se ProdutoService depende de PessoaService
        PedidoVendaService pedidoVendaService = new PedidoVendaService(pessoaService, produtoService);


        while (true) {
            mostrarMenu(); 
            System.out.print("Escolha uma opção: ");
            String opcao = scanner.nextLine();

            switch (opcao) {
                case "1":
                    pessoaService.cadastrarPessoa(scanner);
                    break;
                case "2":
                    pessoaService.listarPessoas();
                    break;
                case "3":
                    pessoaService.atualizarPessoa(scanner);
                    break;
                case "4":
                    pessoaService.excluirPessoa(scanner);
                    break;
                case "5":
                    produtoService.cadastrarProduto(scanner);
                    break;
                case "6":
                    produtoService.listarProdutos();
                    break;
                case "7":
                    produtoService.atualizarProduto(scanner);
                    break;
                case "8":
                    produtoService.excluirProduto(scanner);
                    break;
                case "9":
                    pedidoVendaService.cadastrarPedidoVenda(scanner);
                    break;
                case "10":
                    pedidoVendaService.listarPedidosVenda();
                    break;
                case "11":
                    pedidoVendaService.atualizarPedidoVenda(scanner);
                    break;
                case "12":
                    pedidoVendaService.excluirPedidoVenda(scanner);
                    break;
                case "0":
                    System.out.println("Saindo...");
                    scanner.close(); // Boa prática fechar o Scanner ao sair
                    return;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n--- MENU PRINCIPAL ---");
        try (BufferedReader br = new BufferedReader(new FileReader("menu.txt"))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                System.out.println(linha);
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo de menu (menu.txt): " + e.getMessage());
            System.out.println("Por favor, certifique-se de que o arquivo 'menu.txt' existe no diretório do programa.");
            // Fallback para menu hardcoded em caso de erro, ou pode optar por sair do programa.
            System.out.println("0. Sair"); // Garante que a opção de sair sempre apareça em caso de erro.
        }
        System.out.println("----------------------");
    }
}