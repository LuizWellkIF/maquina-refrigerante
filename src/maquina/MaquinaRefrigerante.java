package maquina;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Representa a versão inicial (pré-refatoração) da Máquina de Refrigerantes.
 * Concentra o controle de estoque, o gerenciamento financeiro isolado (troco vs. vendas)
 * e todo o fluxo de validação e cálculo da compra em uma única classe.
 */
public class MaquinaRefrigerante {

    // =========================================================================
    // BLOCO 1: ESTRUTURA DE DADOS E ISOLAMENTO FINANCEIRO
    // =========================================================================
    // Define o catálogo de produtos e separa fisicamente o dinheiro em dois mapas
    // distintos. Essa separação garante a regra de negócio principal: o dinheiro
    // inserido pela manutenção para troco nunca se mistura com a receita das vendas.
    private List<Produto> produtos;
    private Map<Double, Integer> caixaTroco;
    private Map<Double, Integer> caixaVendas;

    // Denominações aceitas ordenadas da maior para a menor para viabilizar o
    // algoritmo guloso (greedy) no momento de calcular o troco.
    private static final double[] DENOMINACOES = {10.0, 5.0, 2.0, 1.0, 0.5};

    // =========================================================================
    // BLOCO 2: INICIALIZAÇÃO DO ESTADO DA MÁQUINA
    // =========================================================================
    // Zera os compartimentos de cédulas e moedas em ambos os caixas e pré-carrega
    // a máquina com 5 produtos de preços distintos para operação imediata.
    public MaquinaRefrigerante() {
        this.produtos = new ArrayList<>();
        this.caixaTroco = new LinkedHashMap<>();
        this.caixaVendas = new LinkedHashMap<>();

        for (double valor : DENOMINACOES) {
            caixaTroco.put(valor, 0);
            caixaVendas.put(valor, 0);
        }

        produtos.add(new Produto("Coca-Cola", 5.50, 5));
        produtos.add(new Produto("Guaraná", 4.50, 5));
        produtos.add(new Produto("Fanta Laranja", 4.00, 5));
        produtos.add(new Produto("Sprite", 5.00, 5));
        produtos.add(new Produto("Água Mineral", 2.50, 5));
    }

    // =========================================================================
    // BLOCO 3: OPERAÇÕES DE MANUTENÇÃO E RELATÓRIO DE RENDA
    // =========================================================================
    // Métodos exclusivos do operador/técnico:
    // - adicionarDinheiroTroco: abastece apenas o reservatório de troco.
    // - adicionarProduto: repõe estoque de um item existente ou cadastra um novo.
    // - getTotalVendas / getTotalCaixaTroco / gerarRelatorioRenda: consolidam e
    //   exibem a arrecadação líquida separada do saldo reservado para troco.
    public boolean adicionarDinheiroTroco(double valor, int quantidade) {
        if (caixaTroco.containsKey(valor) && quantidade > 0) {
            caixaTroco.put(valor, caixaTroco.get(valor) + quantidade);
            return true;
        }
        return false;
    }

    public void adicionarProduto(String nome, double preco, int quantidade) {
        for (Produto p : produtos) {
            if (p.getNome().equalsIgnoreCase(nome)) {
                p.adicionarEstoque(quantidade);
                return;
            }
        }
        produtos.add(new Produto(nome, preco, quantidade));
    }

    public double getTotalVendas() {
        double total = 0.0;
        for (Map.Entry<Double, Integer> entry : caixaVendas.entrySet()) {
            total += entry.getKey() * entry.getValue();
        }
        return total;
    }

    public double getTotalCaixaTroco() {
        double total = 0.0;
        for (Map.Entry<Double, Integer> entry : caixaTroco.entrySet()) {
            total += entry.getKey() * entry.getValue();
        }
        return total;
    }

    public String gerarRelatorioRenda() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RELATÓRIO DE RENDA (CAIXA DE VENDAS) ===\n");
        for (Map.Entry<Double, Integer> entry : caixaVendas.entrySet()) {
            sb.append(String.format("R$ %.2f : %d unidade(s)\n", entry.getKey(), entry.getValue()));
        }
        sb.append(String.format("TOTAL ARRECADADO EM VENDAS: R$ %.2f\n", getTotalVendas()));
        sb.append(String.format("SALDO SEPARADO NO CAIXA DE TROCO: R$ %.2f\n", getTotalCaixaTroco()));
        return sb.toString();
    }

    public List<Produto> getProdutos() {
        return produtos;
    }

    // =========================================================================
    // BLOCO 4: FLUXO DE COMPRA DO CLIENTE (PONTO CRÍTICO DE COMPLEXIDADE)
    // =========================================================================
    // Concentra todas as etapas da venda em um único método com vários desvios
    // condicionais aninhados (elevando a Complexidade Ciclomática de McCabe e o NBD):
    //   1. Valida se o índice e o estoque do produto estão disponíveis.
    //   2. Soma e valida se as cédulas/moedas inseridas são aceitas pela máquina.
    //   3. Verifica se o valor pago cobre o preço do refrigerante.
    //   4. Simula o troco (da maior para a menor nota) usando apenas o caixaTroco.
    //   5. Efetiva a transação (baixa troco, guarda pagamento em vendas e reduz estoque)
    //      somente se for possível devolver o troco exato.
    public String efetuarCompra(int indiceProduto, Map<Double, Integer> pagamento) {
        if (indiceProduto >= 0 && indiceProduto < produtos.size()) {
            Produto produto = produtos.get(indiceProduto);
            if (produto.getQuantidade() > 0) {
                double totalPago = 0.0;
                boolean dinheiroValido = true;

                // Sub-bloco 4.1: Conferência e soma do dinheiro inserido pelo cliente
                for (Map.Entry<Double, Integer> entry : pagamento.entrySet()) {
                    if (caixaVendas.containsKey(entry.getKey()) && entry.getValue() >= 0) {
                        totalPago += entry.getKey() * entry.getValue();
                    } else {
                        dinheiroValido = false;
                        break;
                    }
                }

                if (dinheiroValido) {
                    if (totalPago >= produto.getPreco()) {
                        double trocoNecessario = Math.round((totalPago - produto.getPreco()) * 100.0) / 100.0;
                        Map<Double, Integer> trocoEntregue = new LinkedHashMap<>();
                        double restante = trocoNecessario;

                        // Sub-bloco 4.2: Algoritmo guloso para composição do troco
                        if (trocoNecessario > 0) {
                            for (double valor : DENOMINACOES) {
                                int disponivel = caixaTroco.get(valor);
                                int qtdUsada = 0;
                                while (restante >= valor && disponivel > 0) {
                                    restante = Math.round((restante - valor) * 100.0) / 100.0;
                                    disponivel--;
                                    qtdUsada++;
                                }
                                if (qtdUsada > 0) {
                                    trocoEntregue.put(valor, qtdUsada);
                                }
                            }
                        }

                        // Sub-bloco 4.3: Efetivação atômica (só altera estado se restante == 0)
                        if (restante == 0.0) {
                            for (Map.Entry<Double, Integer> entry : trocoEntregue.entrySet()) {
                                caixaTroco.put(entry.getKey(), caixaTroco.get(entry.getKey()) - entry.getValue());
                            }
                            for (Map.Entry<Double, Integer> entry : pagamento.entrySet()) {
                                caixaVendas.put(entry.getKey(), caixaVendas.get(entry.getKey()) + entry.getValue());
                            }
                            produto.removerUmaUnidade();
                            return String.format("Compra realizada! Produto: %s | Troco: R$ %.2f", produto.getNome(), trocoNecessario);
                        } else {
                            return "Erro: Máquina sem troco suficiente.";
                        }
                    } else {
                        return "Erro: Valor pago insuficiente.";
                    }
                } else {
                    return "Erro: Cédula ou moeda inválida.";
                }
            } else {
                return "Erro: Produto sem estoque.";
            }
        } else {
            return "Erro: Produto inválido.";
        }
    }
}
