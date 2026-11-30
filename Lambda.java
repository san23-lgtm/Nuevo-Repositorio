
import java.util.ArrayList;

public class Lambda{
    public static void main(String[] args) {
        ArrayList<String> Lenguajes = new ArrayList<>();
        Lenguajes.add("Java");
        Lenguajes.add("phyton");
        Lenguajes.add("JavaScript");

        // for(String Lenguaje : Lenguajes ){
        //    System.out.println("Lenguaje");
        //}

        Lenguajes.forEach(Lenguaje -> System.out.println(Lenguaje));
    }
}
