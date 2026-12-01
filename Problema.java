import java.util.ArrayList;
import java.util.List;

public class Problema {

    private double[] funcaoObjetivo;
    private List<double[]> listaCoeficientes = new ArrayList<>();
    private List<String> listaOperadores = new ArrayList<>();
    private List<Double> listaLadosDireitos = new ArrayList<>();

    public Problema(double[] funcaoObjetivo, List<double[]> listaCoeficientes, List<String> listaOperadores,
            List<Double> listaLadosDireitos) {
        this.funcaoObjetivo = funcaoObjetivo;
        this.listaCoeficientes = listaCoeficientes;
        this.listaOperadores = listaOperadores;
        this.listaLadosDireitos = listaLadosDireitos;
    }

    public double[] getFuncaoObjetivo() {
        return funcaoObjetivo;
    }

    public void setFuncaoObjetivo(double[] funcaoObjetivo) {
        this.funcaoObjetivo = funcaoObjetivo;
    }

    public List<double[]> getListaCoeficientes() {
        return listaCoeficientes;
    }

    public void setListaCoeficientes(List<double[]> listaCoeficientes) {
        this.listaCoeficientes = listaCoeficientes;
    }

    public List<String> getListaOperadores() {
        return listaOperadores;
    }

    public void setListaOperadores(List<String> listaOperadores) {
        this.listaOperadores = listaOperadores;
    }

    public List<Double> getListaLadosDireitos() {
        return listaLadosDireitos;
    }

    public void setListaLadosDireitos(List<Double> listaLadosDireitos) {
        this.listaLadosDireitos = listaLadosDireitos;
    }

    public void normalizarRestricoes() {
        for (int i = 0; i < listaLadosDireitos.size(); i++) {
            double ladoDireito = listaLadosDireitos.get(i);

            if (ladoDireito < 0) {
                double[] coeficientes = listaCoeficientes.get(i);

                for (int j = 0; j < coeficientes.length; j++) {
                    coeficientes[j] *= -1;
                }

                listaLadosDireitos.set(i, ladoDireito * -1);

                String operador = listaOperadores.get(i);

                if (operador.equals("<=")) {
                    listaOperadores.set(i, ">=");
                } else if (operador.equals(">=")) {
                    listaOperadores.set(i, "<=");
                }
            }
        }
    }

        //aqui cria uma copia independente do problema
    public Problema copia() {
        double[] copiaFuncaoObjetivo = funcaoObjetivo.clone();

        List<double[]> copiaCoeficientes = new ArrayList<>();

        for (double[] coeficientes : listaCoeficientes) {
            copiaCoeficientes.add(coeficientes.clone());
        }

        List<String> copiaOperadores = new ArrayList<>(listaOperadores);
        List<Double> copiaLadosDireitos = new ArrayList<>(listaLadosDireitos);

        return new Problema(
                copiaFuncaoObjetivo,
                copiaCoeficientes,
                copiaOperadores,
                copiaLadosDireitos
        );
    }

    //aqui adiciona uma restricao nova ao problema
    public void adicionarRestricao(
            double[] coeficientes,
            String operador,
            double ladoDireito
    ) {
        if (coeficientes.length != funcaoObjetivo.length) {
            throw new IllegalArgumentException(
                    "A restricao precisa ter um coeficiente para cada variavel."
            );
        }

        listaCoeficientes.add(coeficientes.clone());
        listaOperadores.add(operador);
        listaLadosDireitos.add(ladoDireito);
    }

}
