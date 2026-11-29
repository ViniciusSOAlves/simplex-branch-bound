import java.util.ArrayList;
import java.util.List;

public class Problema {

    private double [] funcaoObjetivo;
    private List<double[]> listaCoeficientes = new ArrayList<>();
    private List<String> listaOperadores = new ArrayList<>();
    private List<Double> listaLadosDireitos = new ArrayList<>();



    public Problema(double[] funcaoObjetivo,List<double[]> listaCoeficientes,List<String> listaOperadores,List<Double> listaLadosDireitos) {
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



}
