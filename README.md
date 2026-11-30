# **Máquina de Refrigerante — Testes, Métricas e Refatoração**

Projeto desenvolvido em **Java** (Eclipse Classic 3.5.0) como trabalho acadêmico, abrangendo o desenvolvimento de uma aplicação de simulação de máquina de refrigerantes, criação de testes unitários com **JUnit 4**, coleta de métricas de software com o plugin **Metrics** e **refatoração** com análise comparativa entre o código original e o refatorado.

## 📋 Requisitos Atendidos

### Regra de Negócio Principal
* **Separação de Caixas:** O dinheiro adicionado na manutenção para troco (`caixaTroco`) **nunca se mistura** com o dinheiro recebido das vendas (`caixaVendas`).

### Lado Cliente
* **Efetuar Compra:** Seleção de produto, inserção de cédulas/moedas válidas, validação de estoque e valor pago.
* **Cálculo do Troco:** Cálculo automático e verificação de disponibilidade de cédulas/moedas exclusivamente no caixa de troco.

### Lado Manutenção
* **Adicionar Dinheiro ao Caixa:** Reposição do caixa de troco com cédulas de **R$ 2,00, R$ 5,00 e R$ 10,00** e moedas de **R$ 0,50 e R$ 1,00**.
* **Adicionar Produto:** Cadastro de novos produtos ou reposição de estoque de produtos já existentes (a máquina já inicia com **5 produtos com preços distintos**).
* **Relatório de Renda:** Exibição detalhada do valor arrecadado em vendas separado do saldo disponível no caixa de troco.

---

## 🗂️ Estrutura do Projeto

Todas as classes estão organizadas no pacote `maquina`:

* `Produto.java` — Modelo de produto (nome, preço e controle de estoque).
* `Main.java` — Interface em console com menus para Cliente e Manutenção.
* `MaquinaRefrigerante.java` — Versão **original** (antes da refatoração), concentrando toda a lógica de negócios e de manipulação de caixas.
* `Caixa.java` — Nova classe **extraída na refatoração**, responsável exclusivamente pelo gerenciamento de cédulas, moedas, lotes e cálculo de troco.
* `MaquinaRefrigeranteRefatorada.java` — Versão **refatorada**, delegando o controle financeiro à classe `Caixa` e utilizando *guard clauses* para eliminar o aninhamento excessivo.
* `MaquinaRefrigeranteTest.java` — Suíte de testes unitários em **JUnit 4**.
* `docs/` — Pasta contendo os prints de evidência dos testes e das métricas coletadas no Eclipse.

---

## ✅ Testes Unitários (JUnit 4)

Foram implementados **5 casos de teste** (acima do mínimo de 4 exigidos), todos executados com sucesso (`Runs: 5/5`, `Errors: 0`, `Failures: 0`):

1. `testCompraComTrocoESeparacaoDeCaixas`: Valida a compra bem-sucedida, o desconto no estoque, o cálculo do troco e a garantia de que o pagamento vai apenas para o caixa de vendas enquanto o troco sai apenas do caixa de troco.
2. `testErroSemTrocoSuficiente`: Garante que a compra é bloqueada quando o caixa de troco não possui saldo suficiente, preservando estoque e vendas.
3. `testErroValorPagoInsuficiente`: Valida o bloqueio quando o valor inserido pelo cliente é menor que o preço do produto.
4. `testErroCedulaInvalida`: Valida a rejeição de cédulas ou moedas não aceitas pela máquina (ex.: R$ 20,00).
5. `testManutencaoAdicionarProdutoEEstoque`: Testa a reposição de estoque de um produto existente e a adição de um novo produto na máquina.

### Evidência da Execução dos Testes
![Resultado dos testes no JUnit 4](docs/junit-testes.png)

---

## 🔧 Refatoração Aplicada

A análise inicial com o plugin **Metrics** apontou alta concentração de linhas e um alerta vermelho de profundidade de blocos aninhados (*Nested Block Depth* = 6) no método `efetuarCompra` da classe `MaquinaRefrigerante`.

Para resolver esses problemas, foram aplicadas duas técnicas principais:

1. **Extração de Classe (`Caixa`):** Toda a lógica de validação de denominações, entrada/saída de lotes de dinheiro, soma de totais e algoritmo de cálculo de troco foi movida para a classe `Caixa`.
2. **Substituição de Condicionais Aninhadas por *Guard Clauses*:** Os blocos `if/else` profundos em `efetuarCompra` foram substituídos por retornos antecipados e pela extração do método auxiliar `calcularTotalPagamento`.

---

## 📊 Comparativo de Métricas (Plugin Metrics — Eclipse 3.5)

### Antes vs. Depois (`MaquinaRefrigerante` → `MaquinaRefrigeranteRefatorada`)

| Métrica | Antes (`MaquinaRefrigerante`) | Depois (`MaquinaRefrigeranteRefatorada`) | Resultado |
| :--- | :--- | :--- | :--- |
| **McCabe Cyclomatic Complexity** *(obrigatória)* | Média: `2,125` / Máx: `8` (`efetuarCompra`) | Média: `1,667` / Máx: `7` (`efetuarCompra`) | Redução da complexidade média e máxima |
| **Nested Block Depth** | Média: `1,75` / Máx: `6` *(alerta vermelho)* | Média: `1,111` / Máx: `2` *(normal)* | Alerta eliminado (-66,7% no máximo) |
| **Method Lines of Code (MLOC)** | Total: `100` / Máx: `57` (`efetuarCompra`) | Total: `56` / Máx: `24` (`efetuarCompra`) | -44% no total e -58% no método principal |
| **Total Lines of Code (LOC)** | `127` | `83` | -34,6% de linhas na classe |
| **Weighted Methods per Class (WMC)** | `17` | `15` | Menor carga total de complexidade |

#### Evidência — Antes da Refatoração (`MaquinaRefrigerante.java`)
![Métricas antes da refatoração](docs/metrics-antes.png)

#### Evidência — Depois da Refatoração (`MaquinaRefrigeranteRefatorada.java`)
![Métricas depois da refatoração](docs/metrics-depois.png)

---

### Métricas da Nova Classe Extraída (`Caixa.java`)

| Métrica | Valor | Análise |
| :--- | :--- | :--- |
| **McCabe Cyclomatic Complexity** | Média: `1,375` / Máx: `3` (`adicionar`) | Complexidade muito baixa em todos os métodos |
| **Nested Block Depth** | Média: `1,125` / Máx: `2` (`adicionar`) | Código limpo e sem aninhamento excessivo |
| **Method Lines of Code (MLOC)** | Total: `36` / Média: `4,5` / Máx: `15` (`calcularTroco`) | Métodos curtos e fáceis de manter |
| **Total Lines of Code (LOC)** | `59` | Classe enxuta |
| **Lack of Cohesion of Methods (LCOM)** | `0` | Coesão perfeita (responsabilidade única) |
| **Weighted Methods per Class (WMC)** | `11` | Baixa complexidade acumulada |

#### Evidência — Classe Extraída (`Caixa.java`)
![Métricas da classe Caixa](docs/metrics-caixa.png)

---

## 🚀 Como Executar

### Pré-requisitos
* **Java:** JDK 6 ou JDK 8 (compatível com o compilador do Eclipse 3.5).
* **IDE:** Eclipse Classic 3.5.0 (Galileo) com o plugin **Metrics** instalado.
* **Testes:** Biblioteca **JUnit 4** no *Build Path* do projeto.

### Passos
1. Importe o projeto no Eclipse (`File` → `Import` → `Existing Projects into Workspace`).
2. Para rodar a aplicação em console, execute `Main.java` (`Run As` → `Java Application`).
3. Para rodar os testes unitários, execute `MaquinaRefrigeranteTest.java` (`Run As` → `JUnit Test`).
4. Para visualizar as métricas, habilite o plugin Metrics nas propriedades do projeto e abra a aba **Metrics** selecionando cada classe individualmente.
