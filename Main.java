import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Main {


   public static void leitor(String path) throws IOException {
    try (BufferedReader buffRead = new BufferedReader(new FileReader(path))) {
        
        String linha;

        while ((linha = buffRead.readLine()) != null) {
            System.out.println(linha.charAt(1));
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
