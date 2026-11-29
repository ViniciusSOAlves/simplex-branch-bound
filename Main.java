import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Main {


   public static void leitor(String path) throws IOException {
    try (BufferedReader buffRead = new BufferedReader(new FileReader(path))) {
        String linha;

       double[] myFunctionNumbers = new double[myArray.length];
        int contador = 0;
        while ((linha = buffRead.readLine()) != null) {
            if(contador == 0){
                String [] myArray = linha.trim().split("\\s+");   
                for (int i = 0; i< (myArray.length);i++ ) {
                    myFunctionNumbers[i] = Double.parseDouble(myArray[i]);
                    System.out.println(myFunctionNumbers[i]);
                }
                
            }
            //else System.out.println(linha);
            contador++;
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
