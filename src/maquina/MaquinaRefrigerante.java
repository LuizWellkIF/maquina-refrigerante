package maquina;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MaquinaRefrigerante {
    private List<Produto> produtos;
    // Dinheiro adicionado na manutenção APENAS para troco
    private Map<Double, Integer> caixaTroco;
    // Dinheiro recebido das vendas (NUNCA se mistura com o caixaTroco)
    private Map<Double, Integer> caixaVendas;

    private static final double[] DENOMINACOES = {10.0, 5.0, 2.0, 1.0, 0.5};

    public MaquinaRefrigerante() {
        this.produtos = new ArrayList<Produto>();
        this.caixaTroco = new LinkedHashMap<Double, Integer>();
        this.caixaVendas = new LinkedHashMap<Double, Integer>();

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

    // Manutenção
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
            sb.append(String.format("R$ %.2f: %d unidade(s)\n", entry.getKey(), entry.getValue()));
        }
        sb.append(String.format("TOTAL ARRECADADO EM VENDAS: R$ %.2f\n", getTotalVendas()));
        sb.append(String.format("SALDO SEPARADO NO CAIXA DE TROCO: R$ %.2f\n", getTotalCaixaTroco()));
        return sb.toString();
    }

    public List<Produto> getProdutos() {
        return produtos;
    }

    // Cliente
    public String efetuarCompra(int indiceProduto, Map<Double, Integer> pagamento) {
        if (indiceProduto >= 0 && indiceProduto < produtos.size()) {
            Produto produto = produtos.get(indiceProduto);
            if (produto.getQuantidade() > 0) {
                double totalPago = 0.0;
                boolean dinheiroValido = true;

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
                        Map<Double, Integer> trocoEntregue = new LinkedHashMap<Double, Integer>();
                        double restante = trocoNecessario;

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

                        if (restante == 0.0) {
                            // Debita apenas do caixa de troco
                            for (Map.Entry<Double, Integer> entry : trocoEntregue.entrySet()) {
                                caixaTroco.put(entry.getKey(), caixaTroco.get(entry.getKey()) - entry.getValue());
                            }
                            // Credita o pagamento apenas no caixa de vendas
                            for (Map.Entry<Double, Integer> entry : pagamento.entrySet()) {
                                caixaVendas.put(entry.getKey(), caixaVendas.get(entry.getKey()) + entry.getValue());
                            }
                            produto.removerUmaUnidade();
                            return String.format("Compra realizada! Produto: %s | Troco: R$ %.2f",
                                    produto.getNome(), trocoNecessario);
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