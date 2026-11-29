import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class Main {


   public static Problema leitor(String path) throws IOException{
    try (BufferedReader buffRead = new BufferedReader(new FileReader(path))) {
        
        String linha;

        //valores referentes ao modelo
        double[] myFunctionNumbers=null;
        
        String operador="";
        double ladoDireito;

        int quantidadeVariaveis = 0;

        List<double[]> listaCoeficientes = new ArrayList<>();
        List<String> listaOperadores = new ArrayList<>();
        List<Double> listaLadosDireitos = new ArrayList<>();
        
        int contador = 0;
        


        while ((linha = buffRead.readLine()) != null) {
            linha = linha.trim();

            if(linha.isEmpty()) continue;

            String [] myArray = linha.split("\\s+"); 
            if(contador == 0){
                quantidadeVariaveis = myArray.length;
                myFunctionNumbers = new double[myArray.length];
                for (int i = 0; i< (myArray.length);i++) {
                    myFunctionNumbers[i] = Double.parseDouble(myArray[i]);
                }
                  
            }
            else{
                int i;

                double[] coeficientes = new double [quantidadeVariaveis];

                for(i = 0; i < quantidadeVariaveis;i++){
                    coeficientes[i] =  Double.parseDouble(myArray[i]);
                }

                operador = myArray[quantidadeVariaveis];
                ladoDireito = Double.parseDouble(myArray[quantidadeVariaveis+1]);

                listaCoeficientes.add(coeficientes);
                listaOperadores.add(operador);
                listaLadosDireitos.add(ladoDireito);
               
            }

            contador++;
        }
        return new Problema(myFunctionNumbers,listaCoeficientes,listaOperadores,listaLadosDireitos);
        
    }
}

    public static void main(String[] args){

        String path = "arquivo.txt";
        

        try {
           Problema p = leitor(path); 

           System.out.println("Função objetivo: " + Arrays.toString(p.getFuncaoObjetivo()));

        for (double[] restricao : p.getListaCoeficientes()) {
            System.out.println(Arrays.toString(restricao));
        }

        System.out.println("Operadores: " + p.getListaOperadores());
        System.out.println("Lado direito: " + p.getListaLadosDireitos());
        System.out.println("Lado Direito: "+ p.getListaLadosDireitos());
           

        } catch (IOException e) {
            System.out.println("Não foi possível carregar o arquivo pois: " + e.getMessage());
        }

        


    }
}
