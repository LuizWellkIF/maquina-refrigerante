package maquina;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Representa a versão refatorada da Máquina de Refrigerantes.
 * Aplica o princípio de Responsabilidade Única (SRP): a máquina agora orquestra
 * apenas o fluxo de venda e estoque, delegando toda a manipulação de cédulas,
 * moedas e cálculo de troco para a classe dedicada {@link Caixa}.
 */
public class MaquinaRefrigeranteRefatorada {

    // =========================================================================
    // BLOCO 1: DELEGAÇÃO FINANCEIRA (EXTRACT CLASS) E ESTRUTURA DE DADOS
    // =========================================================================
    // Em vez de manipular dois Map<Double, Integer> diretamente com código duplicado,
    // a máquina instancia dois objetos independentes da classe Caixa. O isolamento
    // entre o dinheiro de troco (manutenção) e o dinheiro de vendas continua garantido,
    // mas agora com encapsulamento e reuso de lógica.
    private final List<Produto> produtos = new ArrayList<Produto>();
    private final Caixa caixaTroco = new Caixa();
    private final Caixa caixaVendas = new Caixa();

    // =========================================================================
    // BLOCO 2: INICIALIZAÇÃO DO CATÁLOGO DE PRODUTOS
    // =========================================================================
    // O construtor ficou mais limpo: a inicialização das cédulas e moedas foi
    // absorvida pelo construtor da classe Caixa, restando aqui apenas o cadastro
    // dos 5 produtos iniciais com preços distintos.
    public MaquinaRefrigeranteRefatorada() {
        produtos.add(new Produto("Coca-Cola", 5.50, 5));
        produtos.add(new Produto("Guaraná", 4.50, 5));
        produtos.add(new Produto("Fanta Laranja", 4.00, 5));
        produtos.add(new Produto("Sprite", 5.00, 5));
        produtos.add(new Produto("Água Mineral", 2.50, 5));
    }

    // =========================================================================
    // BLOCO 3: OPERAÇÕES DE MANUTENÇÃO E RELATÓRIO DE RENDA
    // =========================================================================
    // Os métodos de manutenção atuam como fachada (delegação direta) para os
    // objetos caixaTroco e caixaVendas, eliminando laços de soma repetidos
    // dentro desta classe e reduzindo seu número de linhas e complexidade.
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

    // =========================================================================
    // BLOCO 4: FLUXO DE COMPRA REFATORADO (GUARD CLAUSES + DELEGAÇÃO)
    // =========================================================================
    // O antigo método em "escada" (múltiplos if/else aninhados) foi linearizado:
    //   1. Guard Clauses (Cláusulas de Guarda): cada condição inválida retorna
    //      imediatamente o erro correspondente, eliminando o aninhamento profundo
    //      (redução drástica no Nested Block Depth e na Complexidade Ciclomática).
    //   2. Cálculo Delegado: o algoritmo guloso de troco agora é executado por
    //      caixaTroco.calcularTroco(), deixando o fluxo da venda legível.
    //   3. Efetivação Atômica: remove o troco do caixaTroco, deposita o pagamento
    //      no caixaVendas e decrementa o estoque apenas após todas as validações.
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

    // =========================================================================
    // BLOCO 5: MÉTODO AUXILIAR EXTRAÍDO (EXTRACT METHOD)
    // =========================================================================
    // Isola a responsabilidade de validar as denominações inseridas e somar o
    // montante pago pelo cliente. Retorna -1 caso alguma cédula/moeda seja
    // inválida, simplificando a leitura do método principal efetuarCompra.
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
