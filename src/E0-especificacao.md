# E0 – Especificação do Projeto

**FATEC Ipiranga "Pastor Enéas Tognini" — Linguagem de Programação I — 2026.2**

---

## Identificação

| Campo                 | Valor                                           |
|-----------------------|-------------------------------------------------|
| **Aluno**             | Paulo Henrique da Silva                         |
| **RA**                | 2040482612044                                   |
| **Tema sorteado**     | Tema 3 – Sistema de Controle Financeiro Pessoal |
| **Parâmetro pessoal** | Capacidade mínima do vetor = 44                 |

---

## 1. Descrição do Sistema

O **Sistema de Controle Financeiro Pessoal** é um aplicativo de console desenvolvido em Java que permite ao usuário registrar, organizar e analisar suas receitas e despesas ao longo do ano. O sistema ajuda o usuário a entender para onde vai seu dinheiro, identificar os maiores gastos e calcular seu saldo disponível.

---

## 2. Entidade Central

### Transação

Representa cada movimentação financeira registrada pelo usuário.

| Atributo      | Tipo     | Descrição                                      |
|---------------|----------|------------------------------------------------|
| `descricao`   | String   | Breve descrição da transação (ex: "Aluguel")   |
| `valor`       | double   | Valor monetário da transação (em reais)        |
| `tipo`        | String   | Classificação: `"receita"` ou `"despesa"`      |
| `categoria`   | String   | Categoria da transação (lista fechada)         |
| `mes`         | int      | Mês em que ocorreu a transação (1 a 12)        |

### Categorias válidas

- Alimentacao
- Salario
- Lazer
- Transporte
- Saude
- Outros

---

## 3. Funcionalidades do Sistema

### F1 — Cadastro de transações
O usuário informa descrição, valor, tipo (receita ou despesa), categoria e mês. O sistema armazena a transação em estruturas de dados internas.

### F2 — Cálculo de saldo total
O sistema soma todas as receitas, soma todas as despesas e exibe o saldo resultante (receitas − despesas).

### F3 — Identificação da maior receita e maior despesa
O sistema percorre todas as transações e exibe qual foi a maior receita e qual foi a maior despesa cadastrada, com descrição e valor.

### F4 — Listagem completa das transações
O sistema exibe todas as transações cadastradas em formato de tabela, com número, descrição, valor, tipo, categoria e mês.

### F5 — Matriz de gastos por categoria e por mês
O sistema organiza os gastos (despesas) em uma matriz bidimensional onde as linhas representam categorias e as colunas representam os meses (1 a 12), com totais por linha e por coluna.

### F6 — Validação de categoria
O sistema verifica se a categoria digitada pelo usuário pertence à lista de categorias válidas. Caso inválida, solicita nova entrada até que uma categoria correta seja informada.

### F7 — Relatório formatado com StringBuilder
O sistema gera um relatório completo no console, reunindo saldo, maior receita, maior despesa, lista de transações e matriz de gastos, utilizando a classe `StringBuilder` para construção eficiente do texto.

### F8 — Persistência em arquivo texto *(prevista para E5)*
O sistema salvará as transações cadastradas em um arquivo `.txt` ao encerrar e as carregará automaticamente ao iniciar, permitindo que o controle financeiro continue entre execuções.

---

## 4. Cronograma de Desenvolvimento

| Entrega | Funcionalidades implementadas          | Prazo  |
|---------|----------------------------------------|--------|
| E1      | F1, F2, F3, F4                         | 04/09  |
| E2      | F5 (+ tudo de E1)                      | 19/09  |
| E3      | F6, F7 (+ tudo de E2)                  | 26/09  |
| E4      | Refatoração em métodos reutilizáveis   | 30/10  |
| E5      | F8 — Persistência em arquivo           | 13/11  |

---

## 5. Restrições e Regras de Negócio

- O vetor de transações deve ter capacidade mínima de **44** posições (parâmetro pessoal do RA).
- O tipo da transação aceita apenas os valores `"receita"` ou `"despesa"`.
- A categoria deve pertencer à lista fechada de categorias válidas.
- O mês deve estar no intervalo de 1 a 12.
- Valores monetários são sempre positivos.
