import java.io.IOException;

public class Main {

    private static final boolean EXIBIR_TABLEAUX_INTERMEDIARIOS = false;

    public static void main(String[] args) {
        String caminho = "./arquivos/modelo7.txt";

        try {
            // aqui le o problema do arquivo
            LeitorProblema leitor = new LeitorProblema();
            Problema problema = leitor.ler(caminho);

            // aqui cria e inicia o branch and bound
            Simplex simplex = new Simplex();

            BranchAndBound branchAndBound = new BranchAndBound(
                    simplex,
                    EXIBIR_TABLEAUX_INTERMEDIARIOS);

            ResultadoSimplex resultado = branchAndBound.resolver(problema);

            // aqui mostra a solucao final
            if (resultado.getStatus() == ResultadoSimplex.Status.OTIMO) {
                double[] solucao = resultado.getValoresVariaveis();

                System.out.println();
                System.out.println("Solucao otima inteira:");

                StringBuilder conclusao = new StringBuilder("Solução Ótima Única Inteira: ");

                for (int i = 0; i < solucao.length; i++) {
                    if (i > 0) {
                        conclusao.append("; ");
                    }

                    conclusao.append("x").append(i + 1).append(" = ").append(formatarValor(solucao[i]));
                }

                conclusao.append("; Zmax = ").append(formatarValor(resultado.getValorZ())).append(".");

                System.out.println(conclusao);
            } else if (resultado.getStatus() == ResultadoSimplex.Status.INVIAVEL) {
                System.out.println(
                        "Nao existe solucao inteira viavel para o problema.");
            } else {
                System.out.println(
                        "O problema foi identificado como ilimitado.");
            }

        } catch (IOException e) {
            System.out.println(
                    "Nao foi possivel ler o arquivo: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println(
                    "Erro nos dados do problema: " + e.getMessage());
        }
    }

    // aqui mostra valores inteiros sem casas decimais
    private static String formatarValor(double valor) {
        double inteiroMaisProximo = Math.rint(valor);

        if (Math.abs(valor - inteiroMaisProximo) < 1e-9) {
            return Long.toString(Math.round(valor));
        }

        return Double.toString(valor);
    }
}