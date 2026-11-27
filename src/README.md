# Sistema de Controle Financeiro Pessoal

**FATEC Ipiranga "Pastor Enéas Tognini" — Linguagem de Programação I — 2026.2**

---

## Identificação

| Campo               | Valor                                          |
|---------------------|------------------------------------------------|
| **Aluno**           | Paulo Henrique da Silva                        |
| **RA**              | 2040482612044                                  |
| **Tema sorteado**   | Tema 3 – Sistema de Controle Financeiro Pessoal |
| **Parâmetro pessoal** | Capacidade mínima do vetor = 44              |

---

## Descrição do Sistema

Aplicativo simples em Java para controlar receitas e despesas de um usuário.  
A entidade central é a **Transação**, composta pelos atributos:
- Descrição
- Valor
- Tipo (receita / despesa)
- Categoria
- Mês

---

## Status das Entregas

| Entrega | Conteúdo                        | Data prevista | Situação      |
|---------|---------------------------------|---------------|---------------|
| E0      | Especificação e requisitos      | 14/08         | ✅ Entregue   |
| E1      | Vetores                         | 04/09         | ✅ Entregue   |
| E2      | Matrizes                        | 19/09         | ✅ Entregue   |
| E3      | Strings e Relatórios            | 26/09         | ✅ Entregue   |
| E4      | Métodos e Modularização         | 30/10         | ⏳ Pendente   |
| E5      | Persistência em Arquivos        | 13/11         | ⏳ Pendente   |
| Defesa  | Apresentação oral               | 13/11         | ⏳ Pendente   |

---

## Estrutura do Repositório

```
fatec-ipiranga-lpi-2026-2-2040482612044-silva/
|-- README.md
|-- E0-especificacao.md
|-- src/
    |-- 2040482612044_PauloHenriquedaSilva_Atividade03_Seq01.java  (E1 - Vetores)
    |-- 2040482612044_PauloHenriquedaSilva_Atividade03_Seq02.java  (E2 - Matrizes)
    |-- 2040482612044_PauloHenriquedaSilva_Atividade03_Seq03.java  (E3 - Strings)
```

---

## O que cada entrega implementa

### E1 — Vetores (`Seq01`)
- Cadastro de transações em vetores paralelos
- Cálculo de saldo total (receitas − despesas)
- Identificação da maior receita e da maior despesa
- Listagem completa das transações

### E2 — Matrizes (`Seq02`)
- Tudo do E1 +
- Menu de categorias fixas
- Matriz bidimensional `gastos[categoria][mês]`
- Totais por categoria e por mês

### E3 — Strings e Relatórios (`Seq03`)
- Tudo do E2 +
- Validação da categoria digitada (lista fechada, case-insensitive)
- Reentrada em caso de categoria inválida
- Relatório completo gerado com `StringBuilder`
- Cabeçalho com nome do aluno e RA
