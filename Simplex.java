import java.util.ArrayList;
import java.util.List;

public class Simplex {

    private static final double EPSILON = 1e-9;

    private enum StatusOtimizacao {
        OTIMO,
        ILIMITADO
    }

    //aqui resolve a relaxacao linear do problema
    public ResultadoSimplex resolver(
            Problema problemaOriginal,
            int numeroNo,
            boolean exibirTableauxIntermediarios
    ) {
        Problema problema = problemaOriginal.copia();
        problema.normalizarRestricoes();

        System.out.println();
        System.out.println("========== No " + numeroNo + " ==========");

        int quantidadeVariaveis = problema.getFuncaoObjetivo().length;
        int quantidadeRestricoes = problema.getListaOperadores().size();

        //aqui monta os nomes das colunas do tableau
        List<String> nomesColunas = new ArrayList<>();

        for (int i = 0; i < quantidadeVariaveis; i++) {
            nomesColunas.add("x" + (i + 1));
        }

        for (int i = 0; i < quantidadeRestricoes; i++) {
            String operador = problema.getListaOperadores().get(i);

            if (operador.equals("<=")) {
                nomesColunas.add("f" + (i + 1));
            } else if (operador.equals(">=")) {
                nomesColunas.add("e" + (i + 1));
                nomesColunas.add("a" + (i + 1));
            } else {
                throw new IllegalArgumentException(
                        "Operador invalido: " + operador
                );
            }
        }

        nomesColunas.add("b");

        int colunaB = nomesColunas.indexOf("b");

        //aqui monta as linhas das restricoes
        double[][] matrizRestricoes
                = new double[quantidadeRestricoes][nomesColunas.size()];

        for (int i = 0; i < quantidadeRestricoes; i++) {
            double[] coeficientes = problema.getListaCoeficientes().get(i);

            for (int j = 0; j < quantidadeVariaveis; j++) {
                int colunaX = nomesColunas.indexOf("x" + (j + 1));
                matrizRestricoes[i][colunaX] = coeficientes[j];
            }

            String operador = problema.getListaOperadores().get(i);

            if (operador.equals("<=")) {
                int colunaFolga = nomesColunas.indexOf("f" + (i + 1));
                matrizRestricoes[i][colunaFolga] = 1;
            } else {
                int colunaExcesso = nomesColunas.indexOf("e" + (i + 1));
                int colunaArtificial = nomesColunas.indexOf("a" + (i + 1));

                matrizRestricoes[i][colunaExcesso] = -1;
                matrizRestricoes[i][colunaArtificial] = 1;
            }

            matrizRestricoes[i][colunaB]
                    = problema.getListaLadosDireitos().get(i);
        }

        //aqui mostra o modelo transformado em matriz
        imprimirModeloTransformado(
                numeroNo,
                nomesColunas,
                matrizRestricoes,
                problema.getFuncaoObjetivo()
        );

        //aqui cria o tableau da fase I
        double[][] tableauFaseI
                = new double[quantidadeRestricoes + 1][nomesColunas.size()];

        for (int i = 0; i < quantidadeRestricoes; i++) {
            for (int j = 0; j < nomesColunas.size(); j++) {
                tableauFaseI[i][j] = matrizRestricoes[i][j];
            }
        }

        int linhaObjetivo = quantidadeRestricoes;
        boolean temArtificial = false;

        //aqui monta a funcao objetivo auxiliar da fase I
        for (int i = 0; i < quantidadeRestricoes; i++) {
            if (problema.getListaOperadores().get(i).equals(">=")) {
                temArtificial = true;

                int colunaArtificial = nomesColunas.indexOf("a" + (i + 1));
                tableauFaseI[linhaObjetivo][colunaArtificial] = 1;
            }
        }

        if (temArtificial) {
            for (int i = 0; i < quantidadeRestricoes; i++) {
                if (problema.getListaOperadores().get(i).equals(">=")) {
                    for (int j = 0; j < nomesColunas.size(); j++) {
                        tableauFaseI[linhaObjetivo][j]
                                -= tableauFaseI[i][j];
                    }
                }
            }
        }

        //aqui identifica as variaveis que comecam na base
        List<String> base = new ArrayList<>();

        for (int i = 0; i < quantidadeRestricoes; i++) {
            String operador = problema.getListaOperadores().get(i);

            if (operador.equals("<=")) {
                base.add("f" + (i + 1));
            } else {
                base.add("a" + (i + 1));
            }
        }

        //aqui resolve a fase I se tiver variaveis artificiais
        if (temArtificial) {
            StatusOtimizacao statusFaseI = otimizar(
                    tableauFaseI,
                    base,
                    nomesColunas,
                    "Fase I",
                    numeroNo,
                    exibirTableauxIntermediarios
            );

            if (statusFaseI == StatusOtimizacao.ILIMITADO) {
                return new ResultadoSimplex(
                        ResultadoSimplex.Status.INVIAVEL,
                        null,
                        Double.NaN
                );
            }

            double valorZa = tableauFaseI[linhaObjetivo][colunaB];

            if (Math.abs(valorZa) > EPSILON) {
                return new ResultadoSimplex(
                        ResultadoSimplex.Status.INVIAVEL,
                        null,
                        Double.NaN
                );
            }
        }

        //aqui tira da base as variaveis artificiais que sobraram
        int i = 0;

        while (i < base.size()) {
            if (!base.get(i).startsWith("a")) {
                i++;
                continue;
            }

            int colunaQueEntra = -1;

            for (int j = 0; j < nomesColunas.size() - 1; j++) {
                String nomeColuna = nomesColunas.get(j);

                if (nomeColuna.startsWith("a") || base.contains(nomeColuna)) {
                    continue;
                }

                if (Math.abs(tableauFaseI[i][j]) > EPSILON) {
                    colunaQueEntra = j;
                    break;
                }
            }

            if (colunaQueEntra != -1) {
                pivotar(
                        tableauFaseI,
                        base,
                        nomesColunas,
                        i,
                        colunaQueEntra
                );

                i++;
            } else {
                if (Math.abs(tableauFaseI[i][colunaB]) > EPSILON) {
                    return new ResultadoSimplex(
                            ResultadoSimplex.Status.INVIAVEL,
                            null,
                            Double.NaN
                    );
                }

                tableauFaseI = removerLinha(tableauFaseI, i);
                base.remove(i);
            }
        }

        //aqui remove as colunas artificiais para montar a fase II
        List<String> nomesColunasFaseII = new ArrayList<>();

        for (String nomeColuna : nomesColunas) {
            if (!nomeColuna.startsWith("a")) {
                nomesColunasFaseII.add(nomeColuna);
            }
        }

        double[][] tableauFaseII = removerColunasArtificiais(
                tableauFaseI,
                nomesColunas,
                nomesColunasFaseII
        );

        int linhaObjetivoFaseII = tableauFaseII.length - 1;
        int colunaBFaseII = nomesColunasFaseII.indexOf("b");

        //aqui monta a funcao objetivo original para Zmax
        for (int j = 0; j < tableauFaseII[linhaObjetivoFaseII].length; j++) {
            tableauFaseII[linhaObjetivoFaseII][j] = 0;
        }

        for (int j = 0; j < quantidadeVariaveis; j++) {
            int colunaX = nomesColunasFaseII.indexOf("x" + (j + 1));

            tableauFaseII[linhaObjetivoFaseII][colunaX]
                    = -problema.getFuncaoObjetivo()[j];
        }

        //aqui ajusta a linha do Z conforme as variaveis que estao na base
        for (int linha = 0; linha < base.size(); linha++) {
            int colunaBase = nomesColunasFaseII.indexOf(base.get(linha));

            if (colunaBase == -1) {
                throw new IllegalStateException(
                        "Nao foi encontrada a coluna da variavel basica: "
                                + base.get(linha)
                );
            }

            double fator = tableauFaseII[linhaObjetivoFaseII][colunaBase];

            for (int j = 0; j < tableauFaseII[linha].length; j++) {
                tableauFaseII[linhaObjetivoFaseII][j]
                        -= fator * tableauFaseII[linha][j];
            }
        }

        //aqui resolve a fase II
        StatusOtimizacao statusFaseII = otimizar(
                tableauFaseII,
                base,
                nomesColunasFaseII,
                "Fase II",
                numeroNo,
                exibirTableauxIntermediarios
        );

        if (statusFaseII == StatusOtimizacao.ILIMITADO) {
            return new ResultadoSimplex(
                    ResultadoSimplex.Status.ILIMITADO,
                    null,
                    Double.NaN
            );
        }

        //aqui pega os valores das variaveis de decisao
        double[] solucao = new double[quantidadeVariaveis];

        for (int linha = 0; linha < base.size(); linha++) {
            String nomeVariavel = base.get(linha);

            if (nomeVariavel.startsWith("x")) {
                int indiceVariavel = Integer.parseInt(
                        nomeVariavel.substring(1)
                ) - 1;

                double valor = tableauFaseII[linha][colunaBFaseII];

                if (Math.abs(valor) < EPSILON) {
                    valor = 0;
                }

                solucao[indiceVariavel] = valor;
            }
        }

        double valorZ = tableauFaseII[linhaObjetivoFaseII][colunaBFaseII];

        return new ResultadoSimplex(
                ResultadoSimplex.Status.OTIMO,
                solucao,
                valorZ
        );
    }


    //aqui mostra o modelo transformado do no
    private void imprimirModeloTransformado(
            int numeroNo,
            List<String> nomesColunas,
            double[][] matrizRestricoes,
            double[] funcaoObjetivo
    ) {
        System.out.println("Modelo transformado do no " + numeroNo);

        StringBuilder objetivo = new StringBuilder("Max Z = ");

        for (int i = 0; i < funcaoObjetivo.length; i++) {
            if (i > 0 && funcaoObjetivo[i] >= 0) {
                objetivo.append(" + ");
            } else if (i > 0) {
                objetivo.append(" - ");
            } else if (funcaoObjetivo[i] < 0) {
                objetivo.append("-");
            }

            objetivo.append(Math.abs(funcaoObjetivo[i]))
                    .append("*x")
                    .append(i + 1);
        }

        System.out.println(objetivo);

        for (int i = 0; i < matrizRestricoes.length; i++) {
            StringBuilder restricao = new StringBuilder();

            for (int j = 0; j < nomesColunas.size() - 1; j++) {
                double coeficiente = matrizRestricoes[i][j];

                if (Math.abs(coeficiente) < EPSILON) {
                    continue;
                }

                if (restricao.length() > 0 && coeficiente > 0) {
                    restricao.append(" + ");
                } else if (coeficiente < 0) {
                    restricao.append(" - ");
                }

                restricao.append(Math.abs(coeficiente))
                        .append("*")
                        .append(nomesColunas.get(j));
            }

            restricao.append(" = ")
                    .append(matrizRestricoes[i][nomesColunas.size() - 1]);

            System.out.println(restricao);
        }

        System.out.println("Colunas do tableau: " + nomesColunas);
    }

        //aqui mostra o tableau separado dos outros
    private void imprimirTableau(
            String titulo,
            double[][] tableau,
            List<String> nomesColunas
    ) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println(titulo);
        System.out.println(nomesColunas);

        for (double[] linha : tableau) {
            System.out.println(java.util.Arrays.toString(linha));
        }

        System.out.println("============================================================");
        System.out.println();
    }

    //aqui repete os pivos ate chegar no tableau otimo
    private StatusOtimizacao otimizar(
            double[][] tableau,
            List<String> base,
            List<String> nomesColunas,
            String fase,
            int numeroNo,
            boolean exibirTableauxIntermediarios
    ) {
        imprimirTableau(
                "Tableau inicial da " + fase + " do no " + numeroNo,
                tableau,
                nomesColunas
        );

        int iteracao = 0;

        while (true) {
            int colunaQueEntra = encontrarColunaQueEntra(tableau);

            if (colunaQueEntra == -1) {
                imprimirTableau(
                        "Tableau otimo da " + fase + " do no " + numeroNo,
                        tableau,
                        nomesColunas
                );

                return StatusOtimizacao.OTIMO;
            }

            int linhaQueSai = encontrarLinhaQueSai(
                    tableau,
                    colunaQueEntra
            );

            if (linhaQueSai == -1) {
                System.out.println(
                        "No " + numeroNo
                                + ": problema ilimitado na " + fase
                );

                return StatusOtimizacao.ILIMITADO;
            }

            String variavelEntrante = nomesColunas.get(colunaQueEntra);
            String variavelSainte = base.get(linhaQueSai);

            pivotar(
                    tableau,
                    base,
                    nomesColunas,
                    linhaQueSai,
                    colunaQueEntra
            );

            iteracao++;

            if (exibirTableauxIntermediarios) {
                System.out.println(
                        "Iteracao " + iteracao
                                + " da " + fase
                                + " do no " + numeroNo
                );
                System.out.println("Entra na base: " + variavelEntrante);
                System.out.println("Sai da base: " + variavelSainte);

                imprimirTableau(
                        "Tableau apos a iteracao " + iteracao,
                        tableau,
                        nomesColunas
                );
            }
        }
    }

    //aqui escolhe qual coluna vai entrar na base
    private int encontrarColunaQueEntra(double[][] tableau) {
        int linhaObjetivo = tableau.length - 1;
        int colunaB = tableau[linhaObjetivo].length - 1;

        int colunaEscolhida = -1;
        double menorValor = 0;

        for (int j = 0; j < colunaB; j++) {
            double valorAtual = tableau[linhaObjetivo][j];

            if (valorAtual < menorValor - EPSILON) {
                menorValor = valorAtual;
                colunaEscolhida = j;
            }
        }

        return colunaEscolhida;
    }

    //aqui escolhe qual linha vai sair usando o teste da razao
    private int encontrarLinhaQueSai(
            double[][] tableau,
            int colunaQueEntra
    ) {
        int linhaObjetivo = tableau.length - 1;
        int colunaB = tableau[0].length - 1;

        int linhaEscolhida = -1;
        double menorRazao = Double.POSITIVE_INFINITY;

        for (int i = 0; i < linhaObjetivo; i++) {
            double coeficiente = tableau[i][colunaQueEntra];

            if (coeficiente > EPSILON) {
                double razao = tableau[i][colunaB] / coeficiente;

                if (razao >= -EPSILON && razao < menorRazao) {
                    menorRazao = razao;
                    linhaEscolhida = i;
                }
            }
        }

        return linhaEscolhida;
    }

    //aqui faz as operacoes do pivo e atualiza a base
    private void pivotar(
            double[][] tableau,
            List<String> base,
            List<String> nomesColunas,
            int linhaPivo,
            int colunaPivo
    ) {
        double elementoPivo = tableau[linhaPivo][colunaPivo];

        for (int j = 0; j < tableau[linhaPivo].length; j++) {
            tableau[linhaPivo][j] /= elementoPivo;
        }

        for (int i = 0; i < tableau.length; i++) {
            if (i != linhaPivo) {
                double fator = tableau[i][colunaPivo];

                for (int j = 0; j < tableau[i].length; j++) {
                    tableau[i][j] -= fator * tableau[linhaPivo][j];
                }
            }
        }

        base.set(linhaPivo, nomesColunas.get(colunaPivo));
    }

    //aqui remove uma linha redundante e mantem a linha objetivo
    private double[][] removerLinha(
            double[][] tableau,
            int linhaRemovida
    ) {
        int ultimaLinha = tableau.length - 1;

        double[][] novoTableau
                = new double[tableau.length - 1][tableau[0].length];

        int linhaDestino = 0;

        for (int linhaOrigem = 0; linhaOrigem < ultimaLinha; linhaOrigem++) {
            if (linhaOrigem != linhaRemovida) {
                System.arraycopy(
                        tableau[linhaOrigem],
                        0,
                        novoTableau[linhaDestino],
                        0,
                        tableau[linhaOrigem].length
                );

                linhaDestino++;
            }
        }

        System.arraycopy(
                tableau[ultimaLinha],
                0,
                novoTableau[novoTableau.length - 1],
                0,
                tableau[ultimaLinha].length
        );

        return novoTableau;
    }

    //aqui cria um tableau sem as colunas artificiais
    private double[][] removerColunasArtificiais(
            double[][] tableau,
            List<String> nomesColunas,
            List<String> nomesColunasFaseII
    ) {
        double[][] novoTableau
                = new double[tableau.length][nomesColunasFaseII.size()];

        for (int i = 0; i < tableau.length; i++) {
            for (int j = 0; j < nomesColunasFaseII.size(); j++) {
                int colunaOriginal
                        = nomesColunas.indexOf(nomesColunasFaseII.get(j));

                novoTableau[i][j] = tableau[i][colunaOriginal];
            }
        }

        return novoTableau;
    }
}