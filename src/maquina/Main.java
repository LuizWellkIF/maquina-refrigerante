package maquina;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        MaquinaRefrigerante maquina = new MaquinaRefrigerante();

        // Carga inicial básica de troco para facilitar testes manuais
        maquina.adicionarDinheiroTroco(2.0, 5);
        maquina.adicionarDinheiroTroco(1.0, 5);
        maquina.adicionarDinheiroTroco(0.5, 5);

        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n=== MÁQUINA DE REFRIGERANTE ===");
            System.out.println("1 - [Cliente] Efetuar Compra");
            System.out.println("2 - [Manutenção] Adicionar Dinheiro ao Caixa de Troco");
            System.out.println("3 - [Manutenção] Adicionar Produto");
            System.out.println("4 - [Manutenção] Relatório de Renda");
            System.out.println("0 - Sair");
            System.out.print("Escolha: ");
            opcao = sc.nextInt();

            if (opcao == 1) {
                List<Produto> produtos = maquina.getProdutos();
                for (int i = 0; i < produtos.size(); i++) {
                    Produto p = produtos.get(i);
                    System.out.printf("%d - %s (R$ %.2f) [Estoque: %d]\n",
                            i, p.getNome(), p.getPreco(), p.getQuantidade());
                }
                System.out.print("Digite o número do produto: ");
                int idx = sc.nextInt();

                Map<Double, Integer> pagamento = new LinkedHashMap<Double, Integer>();
                double[] aceitos = {10.0, 5.0, 2.0, 1.0, 0.5};
                System.out.println("Informe a quantidade de cada cédula/moeda inserida:");
                for (double v : aceitos) {
                    System.out.printf("Quantidade de R$ %.2f: ", v);
                    int q = sc.nextInt();
                    if (q > 0) {
                        pagamento.put(v, q);
                    }
                }
                System.out.println(maquina.efetuarCompra(idx, pagamento));

            } else if (opcao == 2) {
                System.out.print("Valor (10, 5, 2, 1 ou 0.5): ");
                double valor = sc.nextDouble();
                System.out.print("Quantidade: ");
                int qtd = sc.nextInt();
                boolean ok = maquina.adicionarDinheiroTroco(valor, qtd);
                System.out.println(ok ? "Troco adicionado!" : "Valor inválido.");

            } else if (opcao == 3) {
                sc.nextLine();
                System.out.print("Nome do produto: ");
                String nome = sc.nextLine();
                System.out.print("Preço: ");
                double preco = sc.nextDouble();
                System.out.print("Quantidade: ");
                int qtd = sc.nextInt();
                maquina.adicionarProduto(nome, preco, qtd);
                System.out.println("Produto atualizado/adicionado!");

            } else if (opcao == 4) {
                System.out.println(maquina.gerarRelatorioRenda());
            }
        }
        sc.close();
    }
}