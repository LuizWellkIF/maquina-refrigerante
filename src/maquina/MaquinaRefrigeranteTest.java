package maquina;

import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

/**
 * Suíte de testes unitários em JUnit 4 para validar o comportamento da Máquina
 * de Refrigerantes antes e depois da refatoração (testes de regressão).
 * Cobre o fluxo principal de venda com isolamento de caixas, as regras de
 * validação/bloqueio de erros e as operações de manutenção.
 */
public class MaquinaRefrigeranteTest {

    // =========================================================================
    // BLOCO 1: PREPARAÇÃO DO AMBIENTE DE TESTES (FIXTURE / @Before)
    // =========================================================================
    // Garante que cada caso de teste (@Test) receba uma instância nova e limpa
    // da máquina antes de rodar, evitando que o saldo ou estoque alterado em um
    // teste interfira no resultado dos testes seguintes.
    private MaquinaRefrigeranteRefatorada maquina;

    @Before
    public void setUp() {
        maquina = new MaquinaRefrigeranteRefatorada();
    }

    // =========================================================================
    // BLOCO 2: TESTE DO CAMINHO FELIZ E ISOLAMENTO DOS CAIXAS
    // =========================================================================
    // Valida a regra de negócio mais crítica do sistema:
    //   - Abastece R$ 6,50 no caixa de troco e realiza uma compra de R$ 5,50
    //     pagando com nota de R$ 10,00.
    //   - Comprova que os R$ 10,00 foram integralmente para o caixa de vendas,
    //     enquanto os R$ 4,50 de troco saíram exclusivamente do caixa de troco
    //     (sobrando R$ 2,00), além da baixa de 1 unidade no estoque.
    @Test
    public void testCompraComTrocoESeparacaoDeCaixas() {
        maquina.adicionarDinheiroTroco(2.0, 2);
        maquina.adicionarDinheiroTroco(1.0, 2);
        maquina.adicionarDinheiroTroco(0.5, 1);

        Map<Double, Integer> pagamento = new LinkedHashMap<Double, Integer>();
        pagamento.put(10.0, 1);

        String resultado = maquina.efetuarCompra(0, pagamento);

        assertTrue(resultado.startsWith("Compra realizada!"));
        assertEquals(10.0, maquina.getTotalVendas(), 0.001);
        assertEquals(2.0, maquina.getTotalCaixaTroco(), 0.001);
        assertEquals(4, maquina.getProdutos().get(0).getQuantidade());
    }

    // =========================================================================
    // BLOCO 3: TESTES DE EXCEÇÃO E INTEGRIDADE TRANSACIONAL (GUARD CLAUSES)
    // =========================================================================
    // Testa os cenários de falha previstos nas cláusulas de guarda de efetuarCompra:
    //   1. Falta de troco na máquina (cancela a venda sem alterar vendas nem estoque).
    //   2. Pagamento menor que o preço do produto.
    //   3. Inserção de cédula não suportada (ex.: R$ 20,00).
    // Garante que nenhuma operação inválida corrompa o saldo ou o estoque.
    @Test
    public void testErroSemTrocoSuficiente() {
        Map<Double, Integer> pagamento = new LinkedHashMap<Double, Integer>();
        pagamento.put(10.0, 1);

        String resultado = maquina.efetuarCompra(0, pagamento);

        assertEquals("Erro: Máquina sem troco suficiente.", resultado);
        assertEquals(0.0, maquina.getTotalVendas(), 0.001);
        assertEquals(5, maquina.getProdutos().get(0).getQuantidade());
    }

    @Test
    public void testErroValorPagoInsuficiente() {
        Map<Double, Integer> pagamento = new LinkedHashMap<Double, Integer>();
        pagamento.put(2.0, 1);

        String resultado = maquina.efetuarCompra(0, pagamento);

        assertEquals("Erro: Valor pago insuficiente.", resultado);
        assertEquals(0.0, maquina.getTotalVendas(), 0.001);
    }

    @Test
    public void testErroCedulaInvalida() {
        Map<Double, Integer> pagamento = new LinkedHashMap<Double, Integer>();
        pagamento.put(20.0, 1);

        String resultado = maquina.efetuarCompra(0, pagamento);

        assertEquals("Erro: Cédula ou moeda inválida.", resultado);
    }

    // =========================================================================
    // BLOCO 4: TESTE DAS OPERAÇÕES DE MANUTENÇÃO (ESTOQUE E CATÁLOGO)
    // =========================================================================
    // Verifica os dois comportamentos do método adicionarProduto:
    //   - Quando o nome já existe no catálogo (Coca-Cola), apenas soma a nova
    //     quantidade ao estoque atual (5 + 3 = 8).
    //   - Quando é um produto inédito (Pepsi), cria um novo item na lista (5 -> 6).
    @Test
    public void testManutencaoAdicionarProdutoEEstoque() {
        maquina.adicionarProduto("Coca-Cola", 5.50, 3);
        assertEquals(8, maquina.getProdutos().get(0).getQuantidade());

        maquina.adicionarProduto("Pepsi", 4.50, 4);
        assertEquals(6, maquina.getProdutos().size());
    }
}
