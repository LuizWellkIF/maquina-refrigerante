package maquina;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Representa um compartimento financeiro isolado da Máquina de Refrigerantes.
 * Criada durante a refatoração (técnica Extract Class) para encapsular o controle
 * de cédulas/moedas, cálculo de saldos e composição de troco, eliminando a
 * duplicação de código entre o caixa de troco e o caixa de vendas.
 */
public class Caixa {

    // =========================================================================
    // BLOCO 1: ESTRUTURA DE DENOMINAÇÕES E ARMAZENAMENTO EM MEMÓRIA
    // =========================================================================
    // Define as cédulas (R$ 10, R$ 5, R$ 2) e moedas (R$ 1, R$ 0,50) aceitas,
    // ordenadas da maior para a menor para permitir o algoritmo guloso de troco.
    // O LinkedHashMap preserva essa ordem e mapeia cada valor à sua quantidade.
    private static final double[] DENOMINACOES = {10.0, 5.0, 2.0, 1.0, 0.5};
    private final Map<Double, Integer> dinheiro = new LinkedHashMap<>();

    // =========================================================================
    // BLOCO 2: INICIALIZAÇÃO DO COMPARTIMENTO
    // =========================================================================
    // Preenche o mapa com todas as denominações válidas zeradas, garantindo que
    // qualquer consulta ou soma futura não encontre chaves nulas (NullPointerException).
    public Caixa() {
        for (double valor : DENOMINACOES) {
            dinheiro.put(valor, 0);
        }
    }

    // =========================================================================
    // BLOCO 3: VALIDAÇÃO E MOVIMENTAÇÃO DE CÉDULAS E MOEDAS
    // =========================================================================
    // Centraliza toda alteração de saldo do compartimento:
    //   - ehDenominacaoValida: verifica se a nota/moeda é aceita pela máquina.
    //   - adicionar: usado na manutenção para abastecer unidades avulsas.
    //   - adicionarLote / removerLote: usados na efetivação da compra para
    //     depositar o pagamento do cliente ou dar baixa no troco entregue.
    public boolean ehDenominacaoValida(double valor) {
        return dinheiro.containsKey(valor);
    }

    public boolean adicionar(double valor, int quantidade) {
        if (!ehDenominacaoValida(valor) || quantidade <= 0) {
            return false;
        }
        dinheiro.put(valor, dinheiro.get(valor) + quantidade);
        return true;
    }

    public void adicionarLote(Map<Double, Integer> lote) {
        for (Map.Entry<Double, Integer> entry : lote.entrySet()) {
            dinheiro.put(entry.getKey(), dinheiro.get(entry.getKey()) + entry.getValue());
        }
    }

    public void removerLote(Map<Double, Integer> lote) {
        for (Map.Entry<Double, Integer> entry : lote.entrySet()) {
            dinheiro.put(entry.getKey(), dinheiro.get(entry.getKey()) - entry.getValue());
        }
    }

    // =========================================================================
    // BLOCO 4: ALGORITMO GULOSO PARA COMPOSIÇÃO DE TROCO
    // =========================================================================
    // Simula a montagem do troco sem alterar o saldo real do caixa:
    //   - Percorre as denominações da maior para a menor (R$ 10 até R$ 0,50),
    //     consumindo o máximo possível de cada nota/moeda disponível em estoque.
    //   - Utiliza Math.round para evitar imprecisões de ponto flutuante em Java.
    //   - Se ao final restar valor pendente (restante != 0), retorna null para
    //     sinalizar à máquina que não há troco exato disponível.
    public Map<Double, Integer> calcularTroco(double valorTroco) {
        Map<Double, Integer> troco = new LinkedHashMap<>();
        double restante = Math.round(valorTroco * 100.0) / 100.0;

        for (double valor : DENOMINACOES) {
            int disponivel = dinheiro.get(valor);
            int qtdUsada = 0;
            while (restante >= valor && disponivel > 0) {
                restante = Math.round((restante - valor) * 100.0) / 100.0;
                disponivel--;
                qtdUsada++;
            }
            if (qtdUsada > 0) {
                troco.put(valor, qtdUsada);
            }
        }
        return restante == 0.0 ? troco : null;
    }

    // =========================================================================
    // BLOCO 5: CONSULTA DE SALDO E DETALHAMENTO PARA RELATÓRIO
    // =========================================================================
    // Calcula o montante financeiro armazenado no compartimento (valor × qtd)
    // e expõe o mapa detalhado para a emissão do relatório de renda na manutenção.
    public double getTotal() {
        double total = 0.0;
        for (Map.Entry<Double, Integer> entry : dinheiro.entrySet()) {
            total += entry.getKey() * entry.getValue();
        }
        return total;
    }

    public Map<Double, Integer> getDetalhes() {
        return dinheiro;
    }
}
