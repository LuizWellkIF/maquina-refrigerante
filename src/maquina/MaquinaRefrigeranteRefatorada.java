package maquina;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MaquinaRefrigeranteRefatorada {
    private final List<Produto> produtos = new ArrayList<Produto>();
    private final Caixa caixaTroco = new Caixa();
    private final Caixa caixaVendas = new Caixa();

    public MaquinaRefrigeranteRefatorada() {
        produtos.add(new Produto("Coca-Cola", 5.50, 5));
        produtos.add(new Produto("Guaraná", 4.50, 5));
        produtos.add(new Produto("Fanta Laranja", 4.00, 5));
        produtos.add(new Produto("Sprite", 5.00, 5));
        produtos.add(new Produto("Água Mineral", 2.50, 5));
    }

    public boolean adicionarDinheiroTroco(double valor, int quantidade) {
        return caixaTroco.adicionar(valor, quantidade);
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
        return caixaVendas.getTotal();
    }

    public double getTotalCaixaTroco() {
        return caixaTroco.getTotal();
    }

    public String gerarRelatorioRenda() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RELATÓRIO DE RENDA (CAIXA DE VENDAS) ===\n");
        for (Map.Entry<Double, Integer> entry : caixaVendas.getDetalhes().entrySet()) {
            sb.append(String.format("R$ %.2f: %d unidade(s)\n", entry.getKey(), entry.getValue()));
        }
        sb.append(String.format("TOTAL ARRECADADO EM VENDAS: R$ %.2f\n", getTotalVendas()));
        sb.append(String.format("SALDO SEPARADO NO CAIXA DE TROCO: R$ %.2f\n", getTotalCaixaTroco()));
        return sb.toString();
    }

    public List<Produto> getProdutos() {
        return produtos;
    }

    public String efetuarCompra(int indiceProduto, Map<Double, Integer> pagamento) {
        if (indiceProduto < 0 || indiceProduto >= produtos.size()) {
            return "Erro: Produto inválido.";
        }

        Produto produto = produtos.get(indiceProduto);
        if (produto.getQuantidade() <= 0) {
            return "Erro: Produto sem estoque.";
        }

        double totalPago = calcularTotalPagamento(pagamento);
        if (totalPago < 0) {
            return "Erro: Cédula ou moeda inválida.";
        }

        if (totalPago < produto.getPreco()) {
            return "Erro: Valor pago insuficiente.";
        }

        double valorTroco = Math.round((totalPago - produto.getPreco()) * 100.0) / 100.0;
        Map<Double, Integer> trocoEntregue = caixaTroco.calcularTroco(valorTroco);
        if (trocoEntregue == null) {
            return "Erro: Máquina sem troco suficiente.";
        }

        caixaTroco.removerLote(trocoEntregue);
        caixaVendas.adicionarLote(pagamento);
        produto.removerUmaUnidade();

        return String.format("Compra realizada! Produto: %s | Troco: R$ %.2f",
                produto.getNome(), valorTroco);
    }

    private double calcularTotalPagamento(Map<Double, Integer> pagamento) {
        double total = 0.0;
        for (Map.Entry<Double, Integer> entry : pagamento.entrySet()) {
            if (!caixaVendas.ehDenominacaoValida(entry.getKey()) || entry.getValue() < 0) {
                return -1;
            }
            total += entry.getKey() * entry.getValue();
        }
        return total;
    }
}