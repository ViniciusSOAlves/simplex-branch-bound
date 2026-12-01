public class NoBranchAndBound {

    private final int numero;
    private final int numeroPai;
    private final String restricaoGeradora;
    private final Problema problema;

    public NoBranchAndBound(
            int numero,
            int numeroPai,
            String restricaoGeradora,
            Problema problema
    ) {
        this.numero = numero;
        this.numeroPai = numeroPai;
        this.restricaoGeradora = restricaoGeradora;
        this.problema = problema;
    }

    public int getNumero() {
        return numero;
    }

    public int getNumeroPai() {
        return numeroPai;
    }

    public String getRestricaoGeradora() {
        return restricaoGeradora;
    }

    public Problema getProblema() {
        return problema;
    }
}