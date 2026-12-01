
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Main {

    private static final double EPSILON = 1e-9;

    private static int encontrarColunaQueEntra(double[][] tableau) {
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

    public static Problema leitor(String path) throws IOException {
        try (BufferedReader buffRead = new BufferedReader(new FileReader(path))) {

            String linha;

            //valores referentes ao modelo
            double[] myFunctionNumbers = null;

            String operador = "";
            double ladoDireito;

            int quantidadeVariaveis = 0;

            List<double[]> listaCoeficientes = new ArrayList<>();
            List<String> listaOperadores = new ArrayList<>();
            List<Double> listaLadosDireitos = new ArrayList<>();

            int contador = 0;

            while ((linha = buffRead.readLine()) != null) {
                linha = linha.trim();

                if (linha.isEmpty()) {
                    continue;
                }

                String[] myArray = linha.split("\\s+");
                if (contador == 0) {
                    quantidadeVariaveis = myArray.length;
                    myFunctionNumbers = new double[myArray.length];
                    for (int i = 0; i < (myArray.length); i++) {
                        myFunctionNumbers[i] = Double.parseDouble(myArray[i]);
                    }

                } else {
                    int i;

                    double[] coeficientes = new double[quantidadeVariaveis];

                    for (i = 0; i < quantidadeVariaveis; i++) {
                        coeficientes[i] = Double.parseDouble(myArray[i]);
                    }

                    operador = myArray[quantidadeVariaveis];
                    ladoDireito = Double.parseDouble(myArray[quantidadeVariaveis + 1]);

                    listaCoeficientes.add(coeficientes);
                    listaOperadores.add(operador);
                    listaLadosDireitos.add(ladoDireito);

                }

                contador++;
            }
            return new Problema(myFunctionNumbers, listaCoeficientes, listaOperadores, listaLadosDireitos);

        }
    }

    private static int encontrarLinhaQueSai(double[][] tableau, int colunaQueEntra) {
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

    private static void pivotar(double[][] tableau, List<String> base, List<String> nomesColunas, int linhaPivo, int colunaPivo) {

        String variavelEntrante = nomesColunas.get(colunaPivo);
        String variavelSainte = base.get(linhaPivo);
        double elementoPivo = tableau[linhaPivo][colunaPivo];

        System.out.println("Entra na base: " + variavelEntrante);
        System.out.println("Sai da base: " + variavelSainte);

        for (int j = 0; j < tableau[linhaPivo].length; j++) {
            tableau[linhaPivo][j] /= elementoPivo;
        }

        for (int i = 0; i < tableau.length; i++) {
            if (i != linhaPivo) {
                double fator = tableau[i][colunaPivo];

                for (int j = 0; j < tableau[i].length; j++) {
                    tableau[i][j] -= fator * tableau[linhaPivo][j]; //operacoes entre as linhas para zerar as linhas pivo
                }
            }
        }

        base.set(linhaPivo, variavelEntrante);
    }

       public static void main(String[] args) {

        String path = "arquivo.txt";

        try {

            //aqui le o problema e normaliza as restricoes
            Problema p = leitor(path);
            p.normalizarRestricoes();

            //aqui monta os nomes das colunas do tableau
            List<String> nomesColunas = new ArrayList<>();

            for (int i = 0; i < p.getFuncaoObjetivo().length; i++) {
                nomesColunas.add("x" + (i + 1));
            }

            for (int i = 0; i < p.getListaOperadores().size(); i++) {
                String operador = p.getListaOperadores().get(i);

                if (operador.equals("<=")) {
                    nomesColunas.add("f" + (i + 1));
                } else if (operador.equals(">=")) {
                    nomesColunas.add("e" + (i + 1));
                    nomesColunas.add("a" + (i + 1));
                } else {
                    throw new IllegalArgumentException("Operador inválido: " + operador);
                }
            }

            nomesColunas.add("b");

            System.out.println(nomesColunas);
            System.out.println("Quantidade de colunas: " + nomesColunas.size());

            //aqui conta quantas variaveis e restricoes tem no problema
            int n = p.getFuncaoObjetivo().length;

            int m = p.getListaOperadores().size();

            int maiorOuIgual = 0, menorOuIgual = 0;

            for (int i = 0; i < m; i++) {
                if (p.getListaOperadores().get(i).equals("<=")) {
                    menorOuIgual++;
                } else if (p.getListaOperadores().get(i).equals(">=")) {
                    maiorOuIgual++;
                } else {
                    throw new IllegalArgumentException("Operador inválido: " + p.getListaOperadores().get(i));
                }
            }
            int quantidadeRestricoes = p.getListaOperadores().size();
            int quantidadeColunas = nomesColunas.size();

            //aqui cria a matriz com os coeficientes das restricoes
            double[][] matrizRestricoes
                    = new double[quantidadeRestricoes][quantidadeColunas];

            int colunaB = nomesColunas.indexOf("b");

            for (int i = 0; i < quantidadeRestricoes; i++) {
                double[] coeficientes = p.getListaCoeficientes().get(i);

                for (int j = 0; j < coeficientes.length; j++) {
                    int colunaX = nomesColunas.indexOf("x" + (j + 1));
                    matrizRestricoes[i][colunaX] = coeficientes[j];
                }

                String operador = p.getListaOperadores().get(i);

                if (operador.equals("<=")) {
                    int colunaFolga = nomesColunas.indexOf("f" + (i + 1));
                    matrizRestricoes[i][colunaFolga] = 1;
                } else if (operador.equals(">=")) {
                    int colunaExcesso = nomesColunas.indexOf("e" + (i + 1));
                    int colunaArtificial = nomesColunas.indexOf("a" + (i + 1));

                    matrizRestricoes[i][colunaExcesso] = -1;
                    matrizRestricoes[i][colunaArtificial] = 1;
                } else {
                    throw new IllegalArgumentException("Operador inválido: " + operador);
                }

                matrizRestricoes[i][colunaB]
                        = p.getListaLadosDireitos().get(i);
            }

            for (double[] linha : matrizRestricoes) {
                System.out.println(Arrays.toString(linha));
            }

            //aqui monta o tableau da fase I
            double[][] tableauFaseI
                    = new double[quantidadeRestricoes + 1][quantidadeColunas];

            for (int i = 0; i < quantidadeRestricoes; i++) {
                for (int j = 0; j < quantidadeColunas; j++) {
                    tableauFaseI[i][j] = matrizRestricoes[i][j];
                }
            }

            int linhaObjetivo = quantidadeRestricoes;
            boolean temArtificial = false;

            for (int i = 0; i < quantidadeRestricoes; i++) {
                String operador = p.getListaOperadores().get(i);

                if (operador.equals(">=")) {
                    temArtificial = true;
                    int colunaArtificial = nomesColunas.indexOf("a" + (i + 1));
                    tableauFaseI[linhaObjetivo][colunaArtificial] = 1;
                }
            }

            //isso aqui eh uma maneira de fazer as substituicoes para Zmax = somatorio de -ai
            if (temArtificial) {
                for (int i = 0; i < quantidadeRestricoes; i++) {
                    String operador = p.getListaOperadores().get(i);

                    if (operador.equals(">=")) {
                        for (int j = 0; j < quantidadeColunas; j++) {
                            tableauFaseI[linhaObjetivo][j] -= tableauFaseI[i][j];
                        }
                    }
                }
            }

            for (double[] linha : tableauFaseI) {
                System.out.println(Arrays.toString(linha));
            }

            System.out.println("\n\n");

            //aqui identifica quais variaveis comecam na base
            List<String> base = new ArrayList<>();

            for (int i = 0; i < quantidadeRestricoes; i++) {
                String operador = p.getListaOperadores().get(i);

                if (operador.equals("<=")) {
                    base.add("f" + (i + 1));
                } else if (operador.equals(">=")) {
                    base.add("a" + (i + 1));
                }
            }

            //aqui repete os pivos ate chegar no tableau otimo da fase I
            if (temArtificial) {
                int iteracao = 0;

                while (true) {
                    int colunaQueEntra = encontrarColunaQueEntra(tableauFaseI);

                    if (colunaQueEntra == -1) {
                        System.out.println("Tableau ótimo da Fase I.");
                        break;
                    }

                    int linhaQueSai = encontrarLinhaQueSai(
                            tableauFaseI,
                            colunaQueEntra
                    );

                    if (linhaQueSai == -1) {
                        System.out.println("Erro: não foi encontrada linha para o pivô da Fase I.");
                        return;
                    }

                    pivotar(
                            tableauFaseI,
                            base,
                            nomesColunas,
                            linhaQueSai,
                            colunaQueEntra
                    );

                    iteracao++;
                    System.out.println("Tableau da Fase I após a iteração " + iteracao);

                    for (double[] linha : tableauFaseI) {
                        System.out.println(Arrays.toString(linha));
                    }
                }

                //aqui verifica se o problema ficou viavel depois da fase I
                double valorZa = tableauFaseI[linhaObjetivo][colunaB];

                if (Math.abs(valorZa) > EPSILON) {
                    System.out.println("Problema inviável. Valor final de Za: " + valorZa);
                    return;
                }

                System.out.println("Fase I concluída: problema viável.");
            } else {
                System.out.println("Fase I dispensada: não há variáveis artificiais.");
            }




            // FASE II
                        //aqui tira da base as variaveis artificiais que ainda sobraram
            int i = 0;

            while (i < base.size()) {
                if (base.get(i).startsWith("a")) {
                    int colunaQueEntra = -1;

                    for (int j = 0; j < nomesColunas.size() - 1; j++) {
                        String nomeColuna = nomesColunas.get(j);

                        if (nomeColuna.startsWith("a")) {
                            continue;
                        }

                        if (base.contains(nomeColuna)) {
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
                        int colunaBAtual = nomesColunas.indexOf("b");

                        if (Math.abs(tableauFaseI[i][colunaBAtual]) > EPSILON) {
                            throw new IllegalStateException(
                                    "A variavel artificial ficou na base com valor diferente de zero."
                            );
                        }

                        //aqui remove a linha redundante do tableau
                        int ultimaLinha = tableauFaseI.length - 1;
                        double[][] tableauSemLinha
                                = new double[tableauFaseI.length - 1][tableauFaseI[0].length];

                        int linhaDestino = 0;

                        for (int linhaOrigem = 0; linhaOrigem < ultimaLinha; linhaOrigem++) {
                            if (linhaOrigem != i) {
                                System.arraycopy(
                                        tableauFaseI[linhaOrigem],
                                        0,
                                        tableauSemLinha[linhaDestino],
                                        0,
                                        tableauFaseI[linhaOrigem].length
                                );

                                linhaDestino++;
                            }
                        }

                        System.arraycopy(
                                tableauFaseI[ultimaLinha],
                                0,
                                tableauSemLinha[tableauSemLinha.length - 1],
                                0,
                                tableauFaseI[ultimaLinha].length
                        );

                        tableauFaseI = tableauSemLinha;
                        base.remove(i);
                    }
                } else {
                    i++;
                }
            }

            //aqui monta os nomes das colunas da fase II sem as artificiais
            List<String> nomesColunasFaseII = new ArrayList<>();

            for (String nomeColuna : nomesColunas) {
                if (!nomeColuna.startsWith("a")) {
                    nomesColunasFaseII.add(nomeColuna);
                }
            }

            //aqui monta o tableau da fase II sem as colunas artificiais
            double[][] tableauFaseII
                    = new double[tableauFaseI.length][nomesColunasFaseII.size()];

            for (int linha = 0; linha < tableauFaseI.length; linha++) {
                for (int j = 0; j < nomesColunasFaseII.size(); j++) {
                    int colunaOriginal = nomesColunas.indexOf(nomesColunasFaseII.get(j));
                    tableauFaseII[linha][j] = tableauFaseI[linha][colunaOriginal];
                }
            }

            int linhaObjetivoFaseII = tableauFaseII.length - 1;
            int colunaBFaseII = nomesColunasFaseII.indexOf("b");

            //aqui monta a linha da funcao objetivo original para Zmax
            for (int j = 0; j < tableauFaseII[linhaObjetivoFaseII].length; j++) {
                tableauFaseII[linhaObjetivoFaseII][j] = 0;
            }

            for (int j = 0; j < p.getFuncaoObjetivo().length; j++) {
                int colunaX = nomesColunasFaseII.indexOf("x" + (j + 1));

                tableauFaseII[linhaObjetivoFaseII][colunaX]
                        = -p.getFuncaoObjetivo()[j];
            }

            //aqui ajusta a linha do Z conforme as variaveis que estao na base
            for (int linha = 0; linha < base.size(); linha++) {
                int colunaBase = nomesColunasFaseII.indexOf(base.get(linha));

                if (colunaBase == -1) {
                    throw new IllegalStateException(
                            "Nao foi encontrada a coluna da variavel basica: " + base.get(linha)
                    );
                }

                double fator = tableauFaseII[linhaObjetivoFaseII][colunaBase];

                for (int j = 0; j < tableauFaseII[linha].length; j++) {
                    tableauFaseII[linhaObjetivoFaseII][j]
                            -= fator * tableauFaseII[linha][j];
                }
            }

            System.out.println("Tableau inicial da Fase II");

            for (double[] linha : tableauFaseII) {
                System.out.println(Arrays.toString(linha));
            }

            //aqui repete os pivos ate chegar no tableau otimo da fase II
            int iteracaoFaseII = 0;

            while (true) {
                int colunaQueEntra = encontrarColunaQueEntra(tableauFaseII);

                if (colunaQueEntra == -1) {
                    System.out.println("Tableau otimo da Fase II.");
                    break;
                }

                int linhaQueSai = encontrarLinhaQueSai(
                        tableauFaseII,
                        colunaQueEntra
                );

                if (linhaQueSai == -1) {
                    System.out.println("Problema ilimitado na Fase II.");
                    return;
                }

                pivotar(
                        tableauFaseII,
                        base,
                        nomesColunasFaseII,
                        linhaQueSai,
                        colunaQueEntra
                );

                iteracaoFaseII++;
                System.out.println("Tableau da Fase II apos a iteracao " + iteracaoFaseII);

                for (double[] linha : tableauFaseII) {
                    System.out.println(Arrays.toString(linha));
                }
            }

            //aqui pega e mostra o valor final de Z
            double valorZ = tableauFaseII[linhaObjetivoFaseII][colunaBFaseII];

            System.out.println("Valor final de Z: " + valorZ);
            
        } catch (IOException e) {
            System.out.println("Não foi possível carregar o arquivo pois: " + e.getMessage());
        }
    }
}
