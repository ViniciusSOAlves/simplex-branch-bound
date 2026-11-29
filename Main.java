import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class Main {


   public static void leitor(String path) throws IOException {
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
        if(myFunctionNumbers == null){
            System.out.println("arquivo vazio");
            return;
        }
        System.out.println("Coeficientes da função objetivo:");
        for (double coeficiente : myFunctionNumbers) {
            System.out.println(coeficiente);
        }

        for (int i = 0; i < listaCoeficientes.size(); i++) {
            System.out.println("Restrição " + (i + 1));

            for (double coeficiente : listaCoeficientes.get(i)) {
                System.out.println(coeficiente);
            }

            System.out.println("Operador: " + listaOperadores.get(i));
            System.out.println("Lado direito: " + listaLadosDireitos.get(i));
        }
    
        
        
    }

    
    
    }



    public static void main(String[] args){

        String path = "arquivo.txt";
        

        try {
           Main.leitor(path); 
        } catch (IOException e) {
            System.out.println("Não foi possível carregar o arquivo pois: " + e.getMessage());
        }

        


    }
}
