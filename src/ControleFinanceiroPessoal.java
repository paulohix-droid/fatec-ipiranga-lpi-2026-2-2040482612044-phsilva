import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * ============================================================================
 * CENTRO ESTADUAL DE EDUCACAO TECNOLOGICA PAULA SOUZA
 * FACULDADE DE TECNOLOGIA IPIRANGA - PASTOR ENEAS TOGNINI
 * Curso Superior de Tecnologia em Analise e Desenvolvimento de Sistemas
 * Disciplina : Linguagem de Programacao I - 2o semestre de 2026
 * Professor  : Prof. Verissimo
 *
 * PROJETO PRATICO - TEMA 3: SISTEMA DE CONTROLE FINANCEIRO PESSOAL
 * Aluno      : Paulo Henrique da Silva
 * RA         : 2040482612044
 * ============================================================================
 */
public class ControleFinanceiroPessoal {

    // ------------------------------------------------------------------------
    //  CONSTANTES DE DOMINIO, CAPACIDADE E ARQUIVOS (Secao 6.3.1 e 6.4)
    // ------------------------------------------------------------------------
    static final int MAX_LANCAMENTOS = 300; // RN06

    static final String[] NOMES_MESES = {
        "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
        "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    };

    static final String[] MESES_ABREV = {
        "Jan", "Fev", "Mar", "Abr", "Mai", "Jun",
        "Jul", "Ago", "Set", "Out", "Nov", "Dez"
    };

    // Ano nao bissexto: fevereiro com 28 dias (RN03)
    static final int[] DIAS_POR_MES = {
        31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31
    };

    static final String[] CATEGORIAS_RECEITA = {
        "Salário", "Renda extra", "Outras receitas"
    };

    static final String[] CATEGORIAS_DESPESA = {
        "Moradia", "Alimentação", "Transporte", "Saúde",
        "Educação", "Lazer", "Outras despesas"
    };

    static final String ARQ_LANCAMENTOS = "lancamentos.txt";
    static final String ARQ_ORCAMENTOS  = "orcamentos.txt";
    static final String ARQ_RESUMO      = "resumo_anual.txt";

    // ------------------------------------------------------------------------
    //  ESTRUTURAS DE DADOS EM MEMORIA (Arrays Paralelos + Matriz 7x12)
    // ------------------------------------------------------------------------
    static int[]     codigos    = new int[MAX_LANCAMENTOS];
    static String[]  descricoes = new String[MAX_LANCAMENTOS];
    static int[]     tipos      = new int[MAX_LANCAMENTOS];     // 1 = Receita, 2 = Despesa
    static int[]     categorias = new int[MAX_LANCAMENTOS];     // Receita: 1..3 | Despesa: 1..7
    static double[]  valores    = new double[MAX_LANCAMENTOS];
    static int[]     meses      = new int[MAX_LANCAMENTOS];     // 1..12
    static int[]     dias       = new int[MAX_LANCAMENTOS];     // 1..DIAS_POR_MES[mes-1]
    static boolean[] ativos     = new boolean[MAX_LANCAMENTOS]; // true = ativo, false = cancelado

    static int qtdLancamentos = 0;
    static int proximoCodigo  = 1; // RN05

    static double[]   orcamentos           = new double[7];     // RN09 (0 = sem limite)
    static double[]   receitasPorMes       = new double[12];    // Total receitas ativas por mes
    static double[][] despesasCategoriaMes = new double[7][12]; // Matriz [categoria-1][mes-1]

    static Scanner sc = new Scanner(System.in);

    // ========================================================================
    //  METODOS AUXILIARES COMUNS (Quadro 2.3 e Quadro 6.6)
    // ========================================================================

    static int lerInteiro(String mensagem, int min, int max) {
        while (true) {
            System.out.print(mensagem);
            String linha = sc.nextLine().trim();
            try {
                int valor = Integer.parseInt(linha);
                if (valor < min || valor > max) {
                    System.out.println("Valor inválido. Digite um número inteiro entre " + min + " e " + max + ".");
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número inteiro válido.");
            }
        }
    }

    static double lerDecimal(String mensagem, double min, double max, boolean permitirZero) {
        while (true) {
            System.out.print(mensagem);
            String linha = sc.nextLine().trim().replace(",", ".");
            try {
                double valor = Double.parseDouble(linha);
                boolean foraFaixa = permitirZero ? (valor < min || valor > max) : (valor <= min || valor > max);
                if (foraFaixa) {
                    if (permitirZero) {
                        System.out.printf("Valor inválido. Digite um valor entre %.2f e %.2f.%n", min, max);
                    } else {
                        System.out.printf("Valor inválido. Digite um valor maior que %.0f e até %.2f.%n", min, max);
                    }
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um valor numérico válido.");
            }
        }
    }

    // VG01 e VG10: texto obrigatorio e sem o caractere ';'
    static String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = sc.nextLine().trim();
            if (texto.isEmpty()) {
                System.out.println("Campo obrigatório. O texto não pode ficar em branco.");
            } else if (texto.contains(";")) {
                System.out.println("Texto inválido. Não utilize o caractere ';' na descrição.");
            } else {
                return texto;
            }
        }
    }

    static boolean confirmar(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String resp = sc.nextLine().trim();
            if (resp.equalsIgnoreCase("S")) {
                return true;
            } else if (resp.equalsIgnoreCase("N")) {
                return false;
            } else {
                System.out.println("Resposta inválida. Digite S para Sim ou N para Não.");
            }
        }
    }

    // RN03 / V3.03: leitura de dia validado conforme o mes
    static int lerDia(int mes) {
        int maxDias = DIAS_POR_MES[mes - 1];
        while (true) {
            System.out.print("Dia (1 a " + maxDias + "): ");
            String linha = sc.nextLine().trim();
            try {
                int dia = Integer.parseInt(linha);
                if (dia < 1 || dia > maxDias) {
                    System.out.println("Dia inválido. " + NOMES_MESES[mes - 1] + " possui " + maxDias + " dias.");
                } else {
                    return dia;
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número inteiro entre 1 e " + maxDias + ".");
            }
        }
    }

    static int buscarIndiceLancamento(int codigo) {
        for (int i = 0; i < qtdLancamentos; i++) {
            if (codigos[i] == codigo) {
                return i;
            }
        }
        return -1;
    }

    static String nomeCategoria(int tipo, int categoria) {
        if (tipo == 1) {
            return CATEGORIAS_RECEITA[categoria - 1];
        } else {
            return CATEGORIAS_DESPESA[categoria - 1];
        }
    }

    // RN12: atualiza matriz de despesas ou array de receitas
    static void atualizarTotalizadores(int indice, double valorDelta) {
        int mesIdx = meses[indice] - 1;
        if (tipos[indice] == 1) {
            receitasPorMes[mesIdx] += valorDelta;
        } else {
            int catIdx = categorias[indice] - 1;
            despesasCategoriaMes[catIdx][mesIdx] += valorDelta;
        }
    }

    static double totalDespesasMes(int mesIdx) {
        double soma = 0.0;
        for (int c = 0; c < 7; c++) {
            soma += despesasCategoriaMes[c][mesIdx];
        }
        return soma;
    }

    static double totalDespesasCategoria(int catIdx) {
        double soma = 0.0;
        for (int m = 0; m < 12; m++) {
            soma += despesasCategoriaMes[catIdx][m];
        }
        return soma;
    }

    static double saldoMes(int mesIdx) {
        return receitasPorMes[mesIdx] - totalDespesasMes(mesIdx);
    }

    // RN10: alerta de orcamento excedido (nao bloqueia o registro)
    static void verificarOrcamento(int catIdx, int mesIdx) {
        double limite = orcamentos[catIdx];
        if (limite > 0.0) {
            double gasto = despesasCategoriaMes[catIdx][mesIdx];
            if (gasto > limite) {
                double excedente = gasto - limite;
                System.out.println("*** ALERTA: orçamento de " + CATEGORIAS_DESPESA[catIdx]
                        + " em " + NOMES_MESES[mesIdx] + " EXCEDIDO.");
                System.out.printf("Orçamento: R$ %.2f | Gasto no mês: R$ %.2f | Excedente: R$ %.2f%n",
                        limite, gasto, excedente);
            }
        }
    }

    // ========================================================================
    //  PERSISTENCIA EM ARQUIVOS TEXTO (RF15 e RF16 - Secao 6.4)
    // ========================================================================

    // RF15: Carrega orcamentos.txt e lancamentos.txt na ordem e reconstroi totais
    static void carregarDados() {
        System.out.println("=== CARREGANDO DADOS ===");
        carregarOrcamentos();
        int carregados = carregarLancamentos();
        recalcularTotais();
        if (carregados > 0) {
            System.out.println("Totalizadores reconstruídos. Próximo código de lançamento: " + proximoCodigo);
        } else {
            System.out.println("Próximo código de lançamento: " + proximoCodigo);
        }
    }

    static int carregarOrcamentos() {
        for (int i = 0; i < 7; i++) {
            orcamentos[i] = 0.0;
        }

        int carregados = 0;
        int ignoradas = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(ARQ_ORCAMENTOS, StandardCharsets.UTF_8))) {
            String linha = br.readLine(); // Descarta cabecalho CATEGORIA;LIMITE
            if (linha == null) {
                return 0;
            }

            int numLinha = 1;
            while ((linha = br.readLine()) != null) {
                numLinha++;
                if (linha.trim().isEmpty()) {
                    continue;
                }
                try {
                    String[] partes = linha.split(";");
                    if (partes.length != 2) {
                        throw new IllegalArgumentException("quantidade de campos incorreta");
                    }
                    int cat = Integer.parseInt(partes[0].trim());
                    double limite = Double.parseDouble(partes[1].trim());
                    if (cat < 1 || cat > 7 || limite < 0.0) {
                        throw new IllegalArgumentException("categoria ou limite fora da faixa");
                    }
                    orcamentos[cat - 1] = limite;
                    carregados++;
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    ignoradas++;
                    System.out.println(ARQ_ORCAMENTOS + ": linha " + numLinha + " ignorada - formato numérico inválido.");
                } catch (IllegalArgumentException e) {
                    ignoradas++;
                    System.out.println(ARQ_ORCAMENTOS + ": linha " + numLinha + " ignorada - " + e.getMessage() + ".");
                }
            }
            System.out.println(ARQ_ORCAMENTOS + ": " + carregados + " registro(s) carregado(s), "
                    + ignoradas + " linha(s) ignorada(s)");
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo " + ARQ_ORCAMENTOS + " não encontrado. Todas as categorias sem limite.");
        } catch (IOException e) {
            System.out.println("Erro ao ler " + ARQ_ORCAMENTOS + ": " + e.getMessage());
        }
        return carregados;
    }

    static int carregarLancamentos() {
        qtdLancamentos = 0;
        int carregados = 0;
        int ignoradas = 0;
        int naoCarregadasCapacidade = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(ARQ_LANCAMENTOS, StandardCharsets.UTF_8))) {
            String linha = br.readLine(); // Descarta cabecalho CODIGO;TIPO;CATEGORIA;DESCRICAO;VALOR;MES;DIA;ATIVO
            if (linha == null) {
                return 0;
            }

            int numLinha = 1;
            while ((linha = br.readLine()) != null) {
                numLinha++;
                if (linha.trim().isEmpty()) {
                    continue;
                }
                if (qtdLancamentos >= MAX_LANCAMENTOS) {
                    naoCarregadasCapacidade++;
                    continue;
                }

                try {
                    String[] partes = linha.split(";");
                    if (partes.length != 8) {
                        throw new IllegalArgumentException("quantidade de campos diferente de 8");
                    }

                    int cod = Integer.parseInt(partes[0].trim());
                    int tipo = Integer.parseInt(partes[1].trim());
                    int cat = Integer.parseInt(partes[2].trim());
                    String desc = partes[3].trim();
                    double val = Double.parseDouble(partes[4].trim());
                    int mes = Integer.parseInt(partes[5].trim());
                    int dia = Integer.parseInt(partes[6].trim());
                    String ativoStr = partes[7].trim();

                    // RN16: Validacoes de integridade na carga
                    if (cod <= 0 || buscarIndiceLancamento(cod) != -1) {
                        throw new IllegalArgumentException("código inválido ou duplicado: " + cod);
                    }
                    if (tipo != 1 && tipo != 2) {
                        throw new IllegalArgumentException("tipo inválido: " + tipo);
                    }
                    if (tipo == 1 && (cat < 1 || cat > 3)) {
                        throw new IllegalArgumentException("categoria de receita inválida: " + cat);
                    }
                    if (tipo == 2 && (cat < 1 || cat > 7)) {
                        throw new IllegalArgumentException("categoria de despesa inválida: " + cat);
                    }
                    if (desc.isEmpty()) {
                        throw new IllegalArgumentException("descrição vazia");
                    }
                    if (val <= 0.0 || val > 1000000.0) {
                        throw new IllegalArgumentException("valor fora da faixa: " + val);
                    }
                    if (mes < 1 || mes > 12) {
                        throw new IllegalArgumentException("mês inválido: " + mes);
                    }
                    if (dia < 1 || dia > DIAS_POR_MES[mes - 1]) {
                        throw new IllegalArgumentException("dia inválido para o mês: " + dia);
                    }
                    if (!ativoStr.equalsIgnoreCase("true") && !ativoStr.equalsIgnoreCase("false")) {
                        throw new IllegalArgumentException("situação booleana inválida: " + ativoStr);
                    }

                    codigos[qtdLancamentos]    = cod;
                    tipos[qtdLancamentos]      = tipo;
                    categorias[qtdLancamentos] = cat;
                    descricoes[qtdLancamentos] = desc;
                    valores[qtdLancamentos]    = val;
                    meses[qtdLancamentos]      = mes;
                    dias[qtdLancamentos]       = dia;
                    ativos[qtdLancamentos]     = Boolean.parseBoolean(ativoStr);

                    qtdLancamentos++;
                    carregados++;
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    ignoradas++;
                    System.out.println(ARQ_LANCAMENTOS + ": linha " + numLinha + " ignorada - erro de conversão/campos.");
                } catch (IllegalArgumentException e) {
                    ignoradas++;
                    System.out.println(ARQ_LANCAMENTOS + ": linha " + numLinha + " ignorada - " + e.getMessage());
                }
            }

            if (naoCarregadasCapacidade > 0) {
                System.out.println("AVISO: capacidade máxima (" + MAX_LANCAMENTOS + ") atingida. "
                        + naoCarregadasCapacidade + " linha(s) não foram carregadas.");
            }
            System.out.println(ARQ_LANCAMENTOS + ": " + carregados + " registro(s) carregado(s), "
                    + ignoradas + " linha(s) ignorada(s)");
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo " + ARQ_LANCAMENTOS + " não encontrado. Nenhum lançamento registrado.");
        } catch (IOException e) {
            System.out.println("Erro ao ler " + ARQ_LANCAMENTOS + ": " + e.getMessage());
        }

        return carregados;
    }

    // RN17: Reconstroi matriz, receitasPorMes e define proximoCodigo = maiorCodigo + 1
    static void recalcularTotais() {
        for (int m = 0; m < 12; m++) {
            receitasPorMes[m] = 0.0;
            for (int c = 0; c < 7; c++) {
                despesasCategoriaMes[c][m] = 0.0;
            }
        }

        int maiorCodigo = 0;
        for (int i = 0; i < qtdLancamentos; i++) {
            if (codigos[i] > maiorCodigo) {
                maiorCodigo = codigos[i];
            }
            if (ativos[i]) {
                atualizarTotalizadores(i, valores[i]);
            }
        }
        proximoCodigo = maiorCodigo + 1;
    }

    // RF16 / RN15: Grava lancamentos.txt em sobrescrita usando ponto decimal
    static boolean salvarLancamentos() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARQ_LANCAMENTOS, StandardCharsets.UTF_8))) {
            bw.write("CODIGO;TIPO;CATEGORIA;DESCRICAO;VALOR;MES;DIA;ATIVO");
            bw.newLine();
            for (int i = 0; i < qtdLancamentos; i++) {
                bw.write(codigos[i] + ";" + tipos[i] + ";" + categorias[i] + ";"
                        + descricoes[i] + ";" + valores[i] + ";" + meses[i] + ";"
                        + dias[i] + ";" + ativos[i]);
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("ATENÇÃO: não foi possível gravar o arquivo " + ARQ_LANCAMENTOS
                    + " (" + e.getMessage() + "). Os dados permanecem apenas em memória.");
            return false;
        }
    }

    // RF16 / RN15: Grava orcamentos.txt (sempre 7 linhas de dados)
    static boolean salvarOrcamentos() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARQ_ORCAMENTOS, StandardCharsets.UTF_8))) {
            bw.write("CATEGORIA;LIMITE");
            bw.newLine();
            for (int c = 0; c < 7; c++) {
                bw.write((c + 1) + ";" + orcamentos[c]);
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("ATENÇÃO: não foi possível gravar o arquivo " + ARQ_ORCAMENTOS
                    + " (" + e.getMessage() + "). Os dados permanecem apenas em memória.");
            return false;
        }
    }

    static void salvarTodosDados() {
        salvarLancamentos();
        salvarOrcamentos();
    }

    // ========================================================================
    //  REQUISITOS FUNCIONAIS (RF01 a RF14)
    // ========================================================================

    // Metodo compartilhado entre RF01 e RF02
    static int registrarLancamento(int tipo) {
        if (qtdLancamentos >= MAX_LANCAMENTOS) {
            System.out.println("ERRO: capacidade máxima de " + MAX_LANCAMENTOS + " lançamentos atingida.");
            return -1;
        }

        String desc = lerTexto("Descrição: ");

        int cat;
        if (tipo == 1) {
            System.out.println("Categorias: 1-Salário 2-Renda extra 3-Outras receitas");
            cat = lerInteiro("Categoria: ", 1, 3);
        } else {
            System.out.println("Categorias: 1-Moradia 2-Alimentação 3-Transporte 4-Saúde 5-Educação");
            System.out.println("            6-Lazer 7-Outras despesas");
            cat = lerInteiro("Categoria: ", 1, 7);
        }

        double valor = lerDecimal("Valor (R$): ", 0.0, 1000000.0, false);
        int mes = lerInteiro("Mês (1 a 12): ", 1, 12);
        int dia = lerDia(mes);

        int idx = qtdLancamentos;
        codigos[idx]    = proximoCodigo++;
        tipos[idx]      = tipo;
        categorias[idx] = cat;
        descricoes[idx] = desc;
        valores[idx]    = valor;
        meses[idx]      = mes;
        dias[idx]       = dia;
        ativos[idx]     = true;
        qtdLancamentos++;

        atualizarTotalizadores(idx, valor);
        return idx;
    }

    // RF01: Registrar receita
    static void registrarReceita() {
        System.out.println("\n--- REGISTRAR RECEITA ---");
        int idx = registrarLancamento(1);
        if (idx != -1) {
            if (salvarLancamentos()) {
                System.out.println("Receita registrada com sucesso! Código: " + codigos[idx]);
                System.out.println("Dados gravados em " + ARQ_LANCAMENTOS + ".");
            }
        }
    }

    // RF02: Registrar despesa (com alertas RN10 e RN11)
    static void registrarDespesa() {
        System.out.println("\n--- REGISTRAR DESPESA ---");
        int idx = registrarLancamento(2);
        if (idx != -1) {
            if (salvarLancamentos()) {
                System.out.println("Despesa registrada com sucesso! Código: " + codigos[idx]);
                System.out.println("Dados gravados em " + ARQ_LANCAMENTOS + ".");
            }
            int catIdx = categorias[idx] - 1;
            int mesIdx = meses[idx] - 1;

            // RN10: Verifica limite do orcamento da categoria no mes
            verificarOrcamento(catIdx, mesIdx);

            // RN11: Verifica se o saldo do mes ficou negativo
            double saldoAtualMes = saldoMes(mesIdx);
            if (saldoAtualMes < 0.0) {
                System.out.printf("*** ALERTA: saldo de %s ficou NEGATIVO (R$ %.2f).%n",
                        NOMES_MESES[mesIdx], saldoAtualMes);
            }
        }
    }

    // RF03: Alterar lancamento (somente descricao e valor de lancamento ativo - RN07)
    static void alterarLancamento() {
        System.out.println("\n--- ALTERAR LANÇAMENTO ---");
        int cod = lerInteiro("Código do lançamento: ", 1, 999999);
        int idx = buscarIndiceLancamento(cod);

        if (idx == -1) {
            System.out.println("Lançamento não encontrado.");
            return;
        }
        if (!ativos[idx]) {
            System.out.println("ERRO: o lançamento " + cod + " está CANCELADO e não pode ser alterado.");
            return;
        }

        String tipoStr = (tipos[idx] == 1) ? "Receita" : "Despesa";
        System.out.printf("Atual: %s | %02d/%02d | %s | %s | R$ %.2f%n",
                descricoes[idx], dias[idx], meses[idx], tipoStr,
                nomeCategoria(tipos[idx], categorias[idx]), valores[idx]);

        String novaDesc = lerTexto("Nova descrição: ");
        double novoValor = lerDecimal("Novo valor (R$): ", 0.0, 1000000.0, false);
        double valorAnterior = valores[idx];

        // RN12: Ajusta totalizadores subtraindo o antigo e somando o novo
        atualizarTotalizadores(idx, -valorAnterior);
        descricoes[idx] = novaDesc;
        valores[idx] = novoValor;
        atualizarTotalizadores(idx, novoValor);

        if (salvarLancamentos()) {
            System.out.printf("Lançamento %d alterado. Valor anterior: R$ %.2f | Novo valor: R$ %.2f%n",
                    cod, valorAnterior, novoValor);
            System.out.println("Dados gravados em " + ARQ_LANCAMENTOS + ".");
        }
    }

    // RF04: Cancelar lancamento (exclusao logica com confirmacao - RN08)
    static void cancelarLancamento() {
        System.out.println("\n--- CANCELAR LANÇAMENTO ---");
        int cod = lerInteiro("Código do lançamento: ", 1, 999999);
        int idx = buscarIndiceLancamento(cod);

        if (idx == -1) {
            System.out.println("Lançamento não encontrado.");
            return;
        }
        if (!ativos[idx]) {
            System.out.println("ERRO: o lançamento " + cod + " já está CANCELADO.");
            return;
        }

        String tipoStr = (tipos[idx] == 1) ? "Receita" : "Despesa";
        String catNome = nomeCategoria(tipos[idx], categorias[idx]);
        System.out.printf("Lançamento %d | %02d/%02d | %s | %s | %s | R$ %.2f%n",
                codigos[idx], dias[idx], meses[idx], tipoStr, catNome, descricoes[idx], valores[idx]);

        if (confirmar("Confirma o cancelamento (S/N)? ")) {
            ativos[idx] = false;
            atualizarTotalizadores(idx, -valores[idx]);
            if (salvarLancamentos()) {
                System.out.println("Lançamento cancelado. Totais de " + catNome
                        + " em " + NOMES_MESES[meses[idx] - 1] + " atualizados.");
            }
        } else {
            System.out.println("Cancelamento abortado.");
        }
    }

    // RF05: Listar lancamentos ativos
    static void listarLancamentos() {
        System.out.println("\n--- LISTA DE LANÇAMENTOS ATIVOS ---");
        double totalRec = 0.0;
        double totalDesp = 0.0;
        int cont = 0;

        for (int i = 0; i < qtdLancamentos; i++) {
            if (ativos[i]) {
                if (cont == 0) {
                    System.out.printf("%-5s %-6s %-8s %-17s %-25s %10s%n",
                            "Cód", "Data", "Tipo", "Categoria", "Descrição", "Valor (R$)");
                    System.out.println("-".repeat(76));
                }
                String tipoStr = (tipos[i] == 1) ? "Receita" : "Despesa";
                String dataStr = String.format("%02d/%02d", dias[i], meses[i]);
                System.out.printf("%-5d %-6s %-8s %-17s %-25s %10.2f%n",
                        codigos[i], dataStr, tipoStr, nomeCategoria(tipos[i], categorias[i]),
                        descricoes[i], valores[i]);
                if (tipos[i] == 1) totalRec += valores[i];
                else               totalDesp += valores[i];
                cont++;
            }
        }

        if (cont == 0) {
            System.out.println("Nenhum lançamento ativo cadastrado.");
        } else {
            System.out.println("-".repeat(76));
            System.out.printf("Receitas: R$ %.2f | Despesas: R$ %.2f | Saldo: R$ %.2f (%d lançamentos)%n",
                    totalRec, totalDesp, (totalRec - totalDesp), cont);
        }
    }

    // RF06: Consultar lancamento por codigo (inclusive cancelados)
    static void consultarLancamento() {
        System.out.println("\n--- CONSULTAR LANÇAMENTO ---");
        int cod = lerInteiro("Código do lançamento: ", 1, 999999);
        int idx = buscarIndiceLancamento(cod);

        if (idx == -1) {
            System.out.println("Lançamento não encontrado.");
            return;
        }

        String tipoStr = (tipos[idx] == 1) ? "Receita" : "Despesa";
        String sitStr = ativos[idx] ? "ATIVO" : "CANCELADO";

        System.out.println("Código    : " + codigos[idx]);
        System.out.println("Descrição : " + descricoes[idx]);
        System.out.println("Tipo      : " + tipoStr);
        System.out.println("Categoria : " + nomeCategoria(tipos[idx], categorias[idx]));
        System.out.printf("Valor     : R$ %.2f%n", valores[idx]);
        System.out.printf("Data      : %02d/%02d (%s)%n", dias[idx], meses[idx], NOMES_MESES[meses[idx] - 1]);
        System.out.println("Situação  : " + sitStr);
    }

    // RF07: Pesquisar despesas por categoria
    static void pesquisarPorCategoria() {
        System.out.println("\n--- PESQUISAR DESPESAS POR CATEGORIA ---");
        System.out.println("Categorias: 1-Moradia 2-Alimentação 3-Transporte 4-Saúde 5-Educação 6-Lazer 7-Outras despesas");
        int cat = lerInteiro("Categoria de despesa (1 a 7): ", 1, 7);

        double total = 0.0;
        int cont = 0;

        System.out.println("\nDespesas da categoria: " + CATEGORIAS_DESPESA[cat - 1]);
        for (int i = 0; i < qtdLancamentos; i++) {
            if (ativos[i] && tipos[i] == 2 && categorias[i] == cat) {
                if (cont == 0) {
                    System.out.printf("%-5s %-6s %-30s %10s%n", "Cód", "Data", "Descrição", "Valor (R$)");
                    System.out.println("-".repeat(55));
                }
                String dataStr = String.format("%02d/%02d", dias[i], meses[i]);
                System.out.printf("%-5d %-6s %-30s %10.2f%n", codigos[i], dataStr, descricoes[i], valores[i]);
                total += valores[i];
                cont++;
            }
        }

        if (cont == 0) {
            System.out.println("Nenhuma despesa ativa encontrada nesta categoria.");
        } else {
            System.out.println("-".repeat(55));
            System.out.printf("Total gasto no ano: R$ %.2f | Valor médio por despesa: R$ %.2f (%d lançamentos)%n",
                    total, (total / cont), cont);
        }
    }

    // RF08: Emitir extrato mensal
    static void emitirExtratoMensal() {
        System.out.println("\n--- EXTRATO MENSAL ---");
        int mes = lerInteiro("Mês (1 a 12): ", 1, 12);

        double recMes = 0.0;
        double despMes = 0.0;
        int cont = 0;

        for (int i = 0; i < qtdLancamentos; i++) {
            if (ativos[i] && meses[i] == mes) {
                if (cont == 0) {
                    System.out.printf("%-5s %-6s %-8s %-17s %-25s %10s%n",
                            "Cód", "Data", "Tipo", "Categoria", "Descrição", "Valor (R$)");
                    System.out.println("-".repeat(76));
                }
                String tipoStr = (tipos[i] == 1) ? "Receita" : "Despesa";
                String dataStr = String.format("%02d/%02d", dias[i], meses[i]);
                System.out.printf("%-5d %-6s %-8s %-17s %-25s %10.2f%n",
                        codigos[i], dataStr, tipoStr, nomeCategoria(tipos[i], categorias[i]),
                        descricoes[i], valores[i]);
                if (tipos[i] == 1) recMes += valores[i];
                else               despMes += valores[i];
                cont++;
            }
        }

        if (cont == 0) {
            System.out.println("Nenhum lançamento neste mês.");
        } else {
            double saldo = recMes - despMes;
            String sit = (saldo >= 0.0) ? "POSITIVO" : "NEGATIVO";
            System.out.println("-".repeat(76));
            System.out.printf("Receitas: R$ %.2f | Despesas: R$ %.2f | Saldo: R$ %.2f (%s)%n",
                    recMes, despMes, saldo, sit);
        }
    }

    // RF09: Definir orcamento mensal por categoria
    static void definirOrcamento() {
        System.out.println("\n--- DEFINIR ORÇAMENTO MENSAL ---");
        System.out.println("Categorias: 1-Moradia 2-Alimentação 3-Transporte 4-Saúde 5-Educação 6-Lazer 7-Outras despesas");
        int cat = lerInteiro("Categoria de despesa (1 a 7): ", 1, 7);
        double limite = lerDecimal("Limite mensal (R$, 0 para sem limite): ", 0.0, 1000000.0, true);

        orcamentos[cat - 1] = limite;
        if (salvarOrcamentos()) {
            System.out.println("Orçamento atualizado e gravado em " + ARQ_ORCAMENTOS + ".");
        }

        System.out.println("\nOrçamentos mensais vigentes:");
        for (int c = 0; c < 7; c++) {
            if (orcamentos[c] == 0.0) {
                System.out.printf("  %d - %-16s: SEM LIMITE%n", (c + 1), CATEGORIAS_DESPESA[c]);
            } else {
                System.out.printf("  %d - %-16s: R$ %.2f%n", (c + 1), CATEGORIAS_DESPESA[c], orcamentos[c]);
            }
        }
    }

    // RF10: Resumo financeiro anual
    static void resumoAnual() {
        System.out.println("\n--- RESUMO FINANCEIRO ANUAL ---");
        System.out.printf("%-12s %14s %14s %14s%n", "Mês", "Receitas", "Despesas", "Saldo");
        System.out.println("-".repeat(58));

        double totalRecAno = 0.0;
        double totalDespAno = 0.0;

        for (int m = 0; m < 12; m++) {
            double rec = receitasPorMes[m];
            double desp = totalDespesasMes(m);
            double saldo = rec - desp;
            totalRecAno += rec;
            totalDespAno += desp;
            System.out.printf("%-12s %14.2f %14.2f %14.2f%n", NOMES_MESES[m], rec, desp, saldo);
        }

        double saldoAno = totalRecAno - totalDespAno;
        String sitAno = (saldoAno >= 0.0) ? "POSITIVO" : "NEGATIVO";
        System.out.println("-".repeat(58));
        System.out.printf("%-12s %14.2f %14.2f %14.2f (%s)%n",
                "TOTAL", totalRecAno, totalDespAno, saldoAno, sitAno);
    }

    // RF11: Relatorio de despesas por categoria e mes (por semestre)
    static void relatorioCategoriaMes() {
        System.out.println("\n--- DESPESAS POR CATEGORIA E MÊS ---");
        int sem = lerInteiro("Semestre (1 = Jan a Jun | 2 = Jul a Dez): ", 1, 2);
        int mesInicio = (sem == 1) ? 0 : 6;
        int mesFim = mesInicio + 6;

        System.out.printf("%n%-17s", "Categoria");
        for (int m = mesInicio; m < mesFim; m++) {
            System.out.printf(" %10s", MESES_ABREV[m]);
        }
        System.out.printf(" %12s%n", "Total");
        System.out.println("-".repeat(17 + 6 * 11 + 13));

        double totalGeralSem = 0.0;
        for (int c = 0; c < 7; c++) {
            System.out.printf("%-17s", CATEGORIAS_DESPESA[c]);
            double somaLinha = 0.0;
            for (int m = mesInicio; m < mesFim; m++) {
                double val = despesasCategoriaMes[c][m];
                System.out.printf(" %10.2f", val);
                somaLinha += val;
            }
            System.out.printf(" %12.2f%n", somaLinha);
            totalGeralSem += somaLinha;
        }

        System.out.println("-".repeat(17 + 6 * 11 + 13));
        System.out.printf("%-17s", "TOTAL");
        for (int m = mesInicio; m < mesFim; m++) {
            System.out.printf(" %10.2f", totalDespesasMes(m));
        }
        System.out.printf(" %12.2f%n", totalGeralSem);
    }

    // RF12: Relatorio de orcamento previsto versus realizado (RN13)
    static void relatorioOrcamento() {
        System.out.println("\n--- ORÇAMENTO PREVISTO X REALIZADO ---");
        int mes = lerInteiro("Mês (1 a 12): ", 1, 12);
        int mesIdx = mes - 1;

        System.out.println("\nORÇAMENTO PREVISTO X REALIZADO - " + NOMES_MESES[mesIdx].toUpperCase());
        System.out.printf("%-17s %11s %11s %11s %10s   %-12s%n",
                "Categoria", "Orçamento", "Gasto", "Diferença", "Utilizado", "Status");
        System.out.println("-".repeat(78));

        int excedidos = 0;
        for (int c = 0; c < 7; c++) {
            double orc = orcamentos[c];
            double gasto = despesasCategoriaMes[c][mesIdx];

            if (orc == 0.0) {
                System.out.printf("%-17s %11s %11.2f %11s %10s   %-12s%n",
                        CATEGORIAS_DESPESA[c], "-", gasto, "-", "-", "SEM LIMITE");
            } else {
                double diff = orc - gasto;
                double perc = (gasto / orc) * 100.0;
                String status;
                if (gasto <= orc) {
                    status = "DENTRO";
                } else {
                    status = "EXCEDIDO";
                    excedidos++;
                }
                System.out.printf("%-17s %11.2f %11.2f %11.2f %9.1f%%   %-12s%n",
                        CATEGORIAS_DESPESA[c], orc, gasto, diff, perc, status);
            }
        }
        System.out.println("-".repeat(78));
        System.out.println("Categorias com orçamento excedido: " + excedidos);
    }

    // RF13: Indicadores financeiros consolidados (RN14)
    static void exibirIndicadores() {
        System.out.println("\n--- INDICADORES FINANCEIROS ANUAIS ---");

        double totalRecAno = 0.0;
        double totalDespAno = 0.0;
        int mesesComDespesa = 0;

        int idxMaiorMes = -1;
        double maiorDespMes = 0.0;

        for (int m = 0; m < 12; m++) {
            totalRecAno += receitasPorMes[m];
            double despM = totalDespesasMes(m);
            totalDespAno += despM;
            if (despM > 0.0) {
                mesesComDespesa++;
                if (despM > maiorDespMes) {
                    maiorDespMes = despM;
                    idxMaiorMes = m;
                }
            }
        }

        if (totalRecAno == 0.0 && totalDespAno == 0.0) {
            System.out.println("Nenhum lançamento ativo registrado para calcular indicadores.");
            return;
        }

        if (idxMaiorMes != -1) {
            System.out.printf("Mês com maior despesa total       : %s (R$ %.2f)%n",
                    NOMES_MESES[idxMaiorMes], maiorDespMes);
        } else {
            System.out.println("Mês com maior despesa total       : Nenhuma despesa registrada");
        }

        int idxMaiorCat = -1;
        double maiorDespCat = 0.0;
        for (int c = 0; c < 7; c++) {
            double despC = totalDespesasCategoria(c);
            if (despC > maiorDespCat) {
                maiorDespCat = despC;
                idxMaiorCat = c;
            }
        }

        if (idxMaiorCat != -1 && totalDespAno > 0.0) {
            double partCat = (maiorDespCat / totalDespAno) * 100.0;
            System.out.printf("Categoria com maior gasto anual   : %s (R$ %.2f - %.1f%% das despesas)%n",
                    CATEGORIAS_DESPESA[idxMaiorCat], maiorDespCat, partCat);
        } else {
            System.out.println("Categoria com maior gasto anual   : Nenhuma despesa registrada");
        }

        if (mesesComDespesa > 0) {
            double mediaMensal = totalDespAno / mesesComDespesa;
            System.out.printf("Média mensal de despesas          : R$ %.2f (em %d mês(es) com gasto)%n",
                    mediaMensal, mesesComDespesa);
        } else {
            System.out.println("Média mensal de despesas          : R$ 0,00");
        }

        if (totalRecAno > 0.0) {
            double percComprometido = (totalDespAno / totalRecAno) * 100.0;
            System.out.printf("Receita anual comprometida        : %.1f%% (R$ %.2f de R$ %.2f)%n",
                    percComprometido, totalDespAno, totalRecAno);
        } else {
            System.out.println("Receita anual comprometida        : Não calculável (nenhuma receita registrada)");
        }
    }

    // RF14: Exportar relatorio anual para resumo_anual.txt
    static void exportarAnual() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARQ_RESUMO, StandardCharsets.UTF_8))) {
            bw.write("==========================================================================================");
            bw.newLine();
            bw.write("RELATÓRIO FINANCEIRO ANUAL - MINHAS FINANÇAS");
            bw.newLine();
            bw.write("Aluno: Paulo Henrique da Silva | RA: 2040482612044");
            bw.newLine();
            bw.write("==========================================================================================");
            bw.newLine();
            bw.newLine();

            // (a) Resumo anual (RF10)
            bw.write("1. RESUMO FINANCEIRO MÊS A MÊS");
            bw.newLine();
            bw.write(String.format("%-12s %14s %14s %14s", "Mês", "Receitas", "Despesas", "Saldo"));
            bw.newLine();
            bw.write("-".repeat(58));
            bw.newLine();

            double totalRecAno = 0.0;
            double totalDespAno = 0.0;
            int mesesComDespesa = 0;
            int idxMaiorMes = -1;
            double maiorDespMes = 0.0;

            for (int m = 0; m < 12; m++) {
                double rec = receitasPorMes[m];
                double desp = totalDespesasMes(m);
                double saldo = rec - desp;
                totalRecAno += rec;
                totalDespAno += desp;
                if (desp > 0.0) {
                    mesesComDespesa++;
                    if (desp > maiorDespMes) {
                        maiorDespMes = desp;
                        idxMaiorMes = m;
                    }
                }
                bw.write(String.format("%-12s %14.2f %14.2f %14.2f", NOMES_MESES[m], rec, desp, saldo));
                bw.newLine();
            }

            double saldoAno = totalRecAno - totalDespAno;
            String sitAno = (saldoAno >= 0.0) ? "POSITIVO" : "NEGATIVO";
            bw.write("-".repeat(58));
            bw.newLine();
            bw.write(String.format("%-12s %14.2f %14.2f %14.2f (%s)",
                    "TOTAL", totalRecAno, totalDespAno, saldoAno, sitAno));
            bw.newLine();
            bw.newLine();

            // (b) Matriz completa de despesas por categoria e mes (12 meses)
            bw.write("2. DESPESAS POR CATEGORIA E MÊS (12 MESES)");
            bw.newLine();
            StringBuilder cabMatriz = new StringBuilder(String.format("%-16s", "Categoria"));
            for (int m = 0; m < 12; m++) {
                cabMatriz.append(String.format(" %8s", MESES_ABREV[m]));
            }
            cabMatriz.append(String.format(" %10s", "Total"));
            bw.write(cabMatriz.toString());
            bw.newLine();
            bw.write("-".repeat(16 + 12 * 9 + 11));
            bw.newLine();

            int idxMaiorCat = -1;
            double maiorDespCat = 0.0;

            for (int c = 0; c < 7; c++) {
                StringBuilder linhaCat = new StringBuilder(String.format("%-16s", CATEGORIAS_DESPESA[c]));
                double somaCat = 0.0;
                for (int m = 0; m < 12; m++) {
                    double v = despesasCategoriaMes[c][m];
                    linhaCat.append(String.format(" %8.2f", v));
                    somaCat += v;
                }
                linhaCat.append(String.format(" %10.2f", somaCat));
                bw.write(linhaCat.toString());
                bw.newLine();

                if (somaCat > maiorDespCat) {
                    maiorDespCat = somaCat;
                    idxMaiorCat = c;
                }
            }

            bw.write("-".repeat(16 + 12 * 9 + 11));
            bw.newLine();
            StringBuilder linhaTotalMes = new StringBuilder(String.format("%-16s", "TOTAL"));
            for (int m = 0; m < 12; m++) {
                linhaTotalMes.append(String.format(" %8.2f", totalDespesasMes(m)));
            }
            linhaTotalMes.append(String.format(" %10.2f", totalDespAno));
            bw.write(linhaTotalMes.toString());
            bw.newLine();
            bw.newLine();

            // (c) Indicadores financeiros (RF13)
            bw.write("3. INDICADORES FINANCEIROS");
            bw.newLine();
            if (idxMaiorMes != -1) {
                bw.write(String.format("- Mês com maior despesa total     : %s (R$ %.2f)",
                        NOMES_MESES[idxMaiorMes], maiorDespMes));
            } else {
                bw.write("- Mês com maior despesa total     : Nenhuma despesa registrada");
            }
            bw.newLine();

            if (idxMaiorCat != -1 && totalDespAno > 0.0) {
                double part = (maiorDespCat / totalDespAno) * 100.0;
                bw.write(String.format("- Categoria de maior gasto anual  : %s (R$ %.2f - %.1f%% das despesas)",
                        CATEGORIAS_DESPESA[idxMaiorCat], maiorDespCat, part));
            } else {
                bw.write("- Categoria de maior gasto anual  : Nenhuma despesa registrada");
            }
            bw.newLine();

            double mediaMensal = (mesesComDespesa > 0) ? (totalDespAno / mesesComDespesa) : 0.0;
            bw.write(String.format("- Média mensal de despesas        : R$ %.2f", mediaMensal));
            bw.newLine();

            if (totalRecAno > 0.0) {
                double comp = (totalDespAno / totalRecAno) * 100.0;
                bw.write(String.format("- Receita anual comprometida      : %.1f%%", comp));
            } else {
                bw.write("- Receita anual comprometida      : Não calculável (sem receitas)");
            }
            bw.newLine();

            System.out.println("Relatório anual exportado para " + ARQ_RESUMO + ".");
        } catch (IOException e) {
            System.out.println("ERRO: não foi possível exportar o relatório anual (" + e.getMessage() + ").");
        }
    }

    // ========================================================================
    //  MENU PRINCIPAL E PONTO DE ENTRADA (Secao 6.8)
    // ========================================================================

    static void exibirMenu() {
        System.out.println("\n============= MINHAS FINANÇAS - CONTROLE FINANCEIRO PESSOAL =============");
        System.out.println("LANÇAMENTOS   1 - Registrar receita");
        System.out.println("              2 - Registrar despesa");
        System.out.println("              3 - Alterar lançamento");
        System.out.println("              4 - Cancelar lançamento");
        System.out.println("CONSULTAS     5 - Listar lançamentos");
        System.out.println("              6 - Consultar lançamento por código");
        System.out.println("              7 - Pesquisar despesas por categoria");
        System.out.println("              8 - Extrato mensal");
        System.out.println("PLANEJAMENTO  9 - Definir orçamento mensal por categoria");
        System.out.println("RELATÓRIOS   10 - Resumo financeiro anual");
        System.out.println("             11 - Despesas por categoria e mês");
        System.out.println("             12 - Orçamento previsto x realizado");
        System.out.println("             13 - Indicadores financeiros");
        System.out.println("ARQUIVOS     14 - Exportar relatório anual (arquivo)");
        System.out.println("              0 - Sair");
        System.out.println("=========================================================================");
    }

    public static void main(String[] args) {
        carregarDados();

        int opcao;
        do {
            exibirMenu();
            System.out.print("Escolha uma opção: ");
            String entrada = sc.nextLine().trim();
            try {
                opcao = Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                opcao = -1;
            }

            switch (opcao) {
                case 1:
                    registrarReceita();
                    break;
                case 2:
                    registrarDespesa();
                    break;
                case 3:
                    alterarLancamento();
                    break;
                case 4:
                    cancelarLancamento();
                    break;
                case 5:
                    listarLancamentos();
                    break;
                case 6:
                    consultarLancamento();
                    break;
                case 7:
                    pesquisarPorCategoria();
                    break;
                case 8:
                    emitirExtratoMensal();
                    break;
                case 9:
                    definirOrcamento();
                    break;
                case 10:
                    resumoAnual();
                    break;
                case 11:
                    relatorioCategoriaMes();
                    break;
                case 12:
                    relatorioOrcamento();
                    break;
                case 13:
                    exibirIndicadores();
                    break;
                case 14:
                    exportarAnual();
                    break;
                case 0:
                    salvarTodosDados();
                    System.out.println("Dados salvos. Encerrando o sistema...");
                    break;
                default:
                    System.out.println("Opção inválida. Digite um número entre 0 e 14.");
            }
        } while (opcao != 0);

        sc.close();
    }
}
