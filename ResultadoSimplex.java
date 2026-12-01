public class ResultadoSimplex {

    public enum Status {
        OTIMO,
        INVIAVEL,
        ILIMITADO
    }

    private final Status status;
    private final double[] valoresVariaveis;
    private final double valorZ;

    public ResultadoSimplex(
            Status status,
            double[] valoresVariaveis,
            double valorZ
    ) {
        this.status = status;

        if (valoresVariaveis == null) {
            this.valoresVariaveis = null;
        } else {
            this.valoresVariaveis = valoresVariaveis.clone();
        }

        this.valorZ = valorZ;
    }

    public Status getStatus() {
        return status;
    }

    public double[] getValoresVariaveis() {
        if (valoresVariaveis == null) {
            return null;
        }

        return valoresVariaveis.clone();
    }

    public double getValorZ() {
        return valorZ;
    }
}