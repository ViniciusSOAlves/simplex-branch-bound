import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LeitorProblema {

    //aqui le o arquivo e monta o problema
    public Problema ler(String caminho) throws IOException {
        List<String> linhas = new ArrayList<>();

        try (BufferedReader leitor =
                     new BufferedReader(new FileReader(caminho))) {
            String linha;

            while ((linha = leitor.readLine()) != null) {
                linha = linha.trim();

                if (!linha.isEmpty()) {
                    linhas.add(linha);
                }
            }
        }

        if (linhas.isEmpty()) {
            throw new IllegalArgumentException("O arquivo esta vazio.");
        }

        //aqui le os coeficientes da funcao objetivo
        String[] termosObjetivo = linhas.get(0).split("\\s+");
        double[] funcaoObjetivo = new double[termosObjetivo.length];

        for (int i = 0; i < termosObjetivo.length; i++) {
            funcaoObjetivo[i] = Double.parseDouble(termosObjetivo[i]);
        }

        List<double[]> listaCoeficientes = new ArrayList<>();
        List<String> listaOperadores = new ArrayList<>();
        List<Double> listaLadosDireitos = new ArrayList<>();

        //aqui le cada restricao
        for (int i = 1; i < linhas.size(); i++) {
            String[] termosRestricao = linhas.get(i).split("\\s+");

            if (termosRestricao.length != funcaoObjetivo.length + 2) {
                throw new IllegalArgumentException(
                        "A restricao na linha " + (i + 1)
                                + " nao tem a quantidade correta de valores."
                );
            }

            double[] coeficientes = new double[funcaoObjetivo.length];

            for (int j = 0; j < funcaoObjetivo.length; j++) {
                coeficientes[j] = Double.parseDouble(termosRestricao[j]);
            }

            String operador = termosRestricao[funcaoObjetivo.length];

            if (!operador.equals("<=") && !operador.equals(">=")) {
                throw new IllegalArgumentException(
                        "Operador invalido na linha " + (i + 1)
                                + ": " + operador
                );
            }

            double ladoDireito = Double.parseDouble(
                    termosRestricao[funcaoObjetivo.length + 1]
            );

            listaCoeficientes.add(coeficientes);
            listaOperadores.add(operador);
            listaLadosDireitos.add(ladoDireito);
        }

        return new Problema(
                funcaoObjetivo,
                listaCoeficientes,
                listaOperadores,
                listaLadosDireitos
        );
    }
}