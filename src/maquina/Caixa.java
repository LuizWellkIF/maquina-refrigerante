package maquina;

import java.util.LinkedHashMap;
import java.util.Map;

public class Caixa {
    private static final double[] DENOMINACOES = {10.0, 5.0, 2.0, 1.0, 0.5};
    private final Map<Double, Integer> dinheiro = new LinkedHashMap<Double, Integer>();

    public Caixa() {
        for (double valor : DENOMINACOES) {
            dinheiro.put(valor, 0);
        }
    }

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

    public Map<Double, Integer> calcularTroco(double valorTroco) {
        Map<Double, Integer> troco = new LinkedHashMap<Double, Integer>();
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