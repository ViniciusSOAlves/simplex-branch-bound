import java.util.ArrayList;
import java.util.List;

public class BranchAndBound {

    private static final double EPSILON = 1e-9;

    private final Simplex simplex;
    private final boolean exibirTableauxIntermediarios;

    public BranchAndBound(Simplex simplex,boolean exibirTableauxIntermediarios) {
        this.simplex = simplex;
        this.exibirTableauxIntermediarios = exibirTableauxIntermediarios;
    }

    //aqui resolve o problema inteiro usando branch and bound
    public ResultadoSimplex resolver(Problema problemaRaiz) {
        List<NoBranchAndBound> nosAtivos = new ArrayList<>();

        int proximoNumeroNo = 1;

        NoBranchAndBound noRaiz = new NoBranchAndBound(
                0,
                -1,
                "raiz",
                problemaRaiz.copia()
        );

        nosAtivos.add(noRaiz);

        double melhorValorZ = Double.NEGATIVE_INFINITY;
        double[] melhorSolucao = null;

        //aqui analisa os nos que ainda estao ativos
        while (!nosAtivos.isEmpty()) {
            NoBranchAndBound noAtual
                    = nosAtivos.remove(nosAtivos.size() - 1); //aqui demonstra uma abordadagem para a direita que foi

            System.out.println();
            System.out.println("Analisando o no " + noAtual.getNumero());

            if (noAtual.getNumeroPai() == -1) {
                System.out.println("No raiz.");
            } else {
                System.out.println(
                        "No filho do no " + noAtual.getNumeroPai()
                );
                System.out.println(
                        "Restricao do ramo: "
                                + noAtual.getRestricaoGeradora()
                );
            }

            //aqui resolve a relaxacao do no atual pelo simplex
            ResultadoSimplex resultado = simplex.resolver(
                    noAtual.getProblema(),
                    noAtual.getNumero(),
                    exibirTableauxIntermediarios
            );

            if (resultado.getStatus() == ResultadoSimplex.Status.INVIAVEL) {
                System.out.println(
                        "No " + noAtual.getNumero()
                                + " podado por inviabilidade."
                );
                continue;
            }

            if (resultado.getStatus() == ResultadoSimplex.Status.ILIMITADO) {
                System.out.println(
                        "A relaxacao do no " + noAtual.getNumero()
                                + " e ilimitada."
                );

                return resultado;
            }

            double limiteSuperior = resultado.getValorZ();
            double[] solucao = resultado.getValoresVariaveis();

            System.out.println("Solucao da relaxacao:");

            for (int i = 0; i < solucao.length; i++) {
                System.out.println("x" + (i + 1) + " = " + solucao[i]);
            }

            System.out.println(
                    "Limitante superior do no: " + limiteSuperior
            );

            //aqui poda o no se o limite nao puder superar a melhor solucao inteira
            if (melhorSolucao != null
                    && limiteSuperior <= melhorValorZ + EPSILON) {
                System.out.println(
                        "No " + noAtual.getNumero()
                                + " podado por limite: "
                                + limiteSuperior
                                + " nao supera a melhor solucao inteira "
                                + melhorValorZ
                );
                continue;
            }

            int indiceFracionario
                    = encontrarVariavelFracionaria(solucao);

            //aqui guarda a solucao se todas as variaveis forem inteiras
            if (indiceFracionario == -1) {
                melhorValorZ = limiteSuperior;
                melhorSolucao = solucao;

                System.out.println(
                        "No " + noAtual.getNumero()
                                + " podado por integralidade."
                );
                System.out.println(
                        "Nova melhor solucao inteira. Z = " + melhorValorZ
                );

                continue;
            }

            //aqui escolhe a variavel fracionaria para ramificar
            double valorFracionario = solucao[indiceFracionario];
            double limiteInferior = Math.floor(valorFracionario);
            double limiteSuperiorRamo = Math.ceil(valorFracionario);

            System.out.println(
                    "Ramificacao em x" + (indiceFracionario + 1)
                            + " = " + valorFracionario
            );

            double[] coeficientesRamo = new double[solucao.length];
            coeficientesRamo[indiceFracionario] = 1;

            //aqui cria o ramo com x menor ou igual ao inteiro abaixo
            Problema problemaMenorIgual = noAtual.getProblema().copia();
            problemaMenorIgual.adicionarRestricao(
                    coeficientesRamo,
                    "<=",
                    limiteInferior
            );

            int numeroNoMenorIgual = proximoNumeroNo++;

            NoBranchAndBound noMenorIgual = new NoBranchAndBound(
                    numeroNoMenorIgual,
                    noAtual.getNumero(),
                    "x" + (indiceFracionario + 1)
                            + " <= " + limiteInferior,
                    problemaMenorIgual
            );

            //aqui cria o ramo com x maior ou igual ao inteiro acima
            Problema problemaMaiorIgual = noAtual.getProblema().copia();
            problemaMaiorIgual.adicionarRestricao(
                    coeficientesRamo,
                    ">=",
                    limiteSuperiorRamo
            );

            int numeroNoMaiorIgual = proximoNumeroNo++;

            NoBranchAndBound noMaiorIgual = new NoBranchAndBound(
                    numeroNoMaiorIgual,
                    noAtual.getNumero(),
                    "x" + (indiceFracionario + 1)
                            + " >= " + limiteSuperiorRamo,
                    problemaMaiorIgual
            );

            nosAtivos.add(noMenorIgual);
            nosAtivos.add(noMaiorIgual);

            System.out.println(
                    "Criado o no " + numeroNoMenorIgual
                            + " com x" + (indiceFracionario + 1)
                            + " <= " + limiteInferior
            );

            System.out.println(
                    "Criado o no " + numeroNoMaiorIgual
                            + " com x" + (indiceFracionario + 1)
                            + " >= " + limiteSuperiorRamo
            );
        }

        if (melhorSolucao == null) {
            System.out.println("Nao foi encontrada solucao inteira viavel.");

            return new ResultadoSimplex(
                    ResultadoSimplex.Status.INVIAVEL,
                    null,
                    Double.NaN
            );
        }

        return new ResultadoSimplex(
                ResultadoSimplex.Status.OTIMO,
                melhorSolucao,
                melhorValorZ
        );
    }

    //aqui procura uma variavel que tenha valor fracionario
    private int encontrarVariavelFracionaria(double[] solucao) {
        for (int i = 0; i < solucao.length; i++) {
            double inteiroMaisProximo = Math.rint(solucao[i]);

            if (Math.abs(solucao[i] - inteiroMaisProximo) > EPSILON) {
                return i;
            }
        }

        return -1;
    }
}