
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

    private static void pivotar(double[][] tableau,List<String> base,List<String> nomesColunas,int linhaPivo,int colunaPivo) {

        String variavelEntrante = nomesColunas.get(colunaPivo);
        String variavelSainte = base.get(linhaPivo);
        double elementoPivo = tableau[linhaPivo][colunaPivo];

        System.out.println("Entra na base: " + variavelEntrante);
        System.out.println("Sai da base: " + variavelSainte);

        for (int j = 0; j< tableau[linhaPivo].length; j++) {
            tableau[linhaPivo][j] /= elementoPivo;
        }

        for (int i = 0; i< tableau.length;i++) {
            if (i != linhaPivo) {
                double fator= tableau[i][colunaPivo];

                for (int j = 0; j < tableau[i].length; j++) {
                    tableau[i][j] -= fator * tableau[linhaPivo][j];
                }
            }
        }

        base.set(linhaPivo, variavelEntrante);
    }

    public static void main(String[] args) {

        String path = "arquivo.txt";

        try {

            Problema p = leitor(path);
            p.normalizarRestricoes();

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

            //isso aqui eh uma maneira de fazer as substituicoes para Zmax = somatorio de -ai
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

            List<String> base = new ArrayList<>();

            for (int i = 0; i < quantidadeRestricoes; i++) {
                String operador = p.getListaOperadores().get(i);

                if (operador.equals("<=")) {
                    base.add("f" + (i + 1));
                } else if (operador.equals(">=")) {
                    base.add("a" + (i + 1));
                }
            }

            int colunaQueEntra = encontrarColunaQueEntra(tableauFaseI);

            if (colunaQueEntra == -1) {
                System.out.println("O tableau já está ótimo.");
            } else {
                int linhaQueSai = encontrarLinhaQueSai(tableauFaseI, colunaQueEntra);

                if (linhaQueSai == -1) {
                    System.out.println("Não foi encontrada uma linha para o pivô.");
                } else {
                    pivotar(
                            tableauFaseI,
                            base,
                            nomesColunas,
                            linhaQueSai,
                            colunaQueEntra
                    );

                    for (double[] linha : tableauFaseI) {
                        System.out.println(Arrays.toString(linha));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Não foi possível carregar o arquivo pois: " + e.getMessage());
        }

    }
}
