package maquina;

import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

public class MaquinaRefrigeranteTest {

    private MaquinaRefrigeranteRefatorada maquina;

    @Before
    public void setUp() {
        maquina = new MaquinaRefrigeranteRefatorada();
    }

    @Test
    public void testCompraComTrocoESeparacaoDeCaixas() {
        // Adiciona R$ 6,50 no caixa de troco (2x R$2, 2x R$1, 1x R$0,50)
        maquina.adicionarDinheiroTroco(2.0, 2);
        maquina.adicionarDinheiroTroco(1.0, 2);
        maquina.adicionarDinheiroTroco(0.5, 1);

        // Compra Coca-Cola (índice 0, preço R$ 5,50) pagando com R$ 10,00
        Map<Double, Integer> pagamento = new LinkedHashMap<Double, Integer>();
        pagamento.put(10.0, 1);

        String resultado = maquina.efetuarCompra(0, pagamento);

        assertTrue(resultado.startsWith("Compra realizada!"));
        // Caixa de vendas recebe os R$ 10,00 pagos (não se mistura com o troco)
        assertEquals(10.0, maquina.getTotalVendas(), 0.001);
        // Caixa de troco tinha R$ 6,50 e devolveu R$ 4,50 -> sobra R$ 2,00
        assertEquals(2.0, maquina.getTotalCaixaTroco(), 0.001);
        // Estoque da Coca-Cola caiu de 5 para 4
        assertEquals(4, maquina.getProdutos().get(0).getQuantidade());
    }

    @Test
    public void testErroSemTrocoSuficiente() {
        // Caixa de troco vazio; cliente tenta pagar Coca-Cola (R$ 5,50) com R$ 10,00
        Map<Double, Integer> pagamento = new LinkedHashMap<Double, Integer>();
        pagamento.put(10.0, 1);

        String resultado = maquina.efetuarCompra(0, pagamento);

        assertEquals("Erro: Máquina sem troco suficiente.", resultado);
        assertEquals(0.0, maquina.getTotalVendas(), 0.001);
        assertEquals(5, maquina.getProdutos().get(0).getQuantidade());
    }

    @Test
    public void testErroValorPagoInsuficiente() {
        // Tenta comprar Coca-Cola (R$ 5,50) pagando apenas R$ 2,00
        Map<Double, Integer> pagamento = new LinkedHashMap<Double, Integer>();
        pagamento.put(2.0, 1);

        String resultado = maquina.efetuarCompra(0, pagamento);

        assertEquals("Erro: Valor pago insuficiente.", resultado);
        assertEquals(0.0, maquina.getTotalVendas(), 0.001);
    }

    @Test
    public void testErroCedulaInvalida() {
        // Tenta pagar com cédula de R$ 20,00 (não aceita pela máquina)
        Map<Double, Integer> pagamento = new LinkedHashMap<Double, Integer>();
        pagamento.put(20.0, 1);

        String resultado = maquina.efetuarCompra(0, pagamento);

        assertEquals("Erro: Cédula ou moeda inválida.", resultado);
    }

    @Test
    public void testManutencaoAdicionarProdutoEEstoque() {
        // Repõe estoque de produto existente
        maquina.adicionarProduto("Coca-Cola", 5.50, 3);
        assertEquals(8, maquina.getProdutos().get(0).getQuantidade());

        // Adiciona um produto novo
        maquina.adicionarProduto("Pepsi", 4.50, 4);
        assertEquals(6, maquina.getProdutos().size());
    }
}