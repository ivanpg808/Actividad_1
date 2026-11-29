package utilidades;

public class Cadena {

    public String generarCadena(int longitud) {
        String str = "";
        String[] palabras = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z"};
        for(int i = 0; i < longitud; i++){
            int indice = (int) (Math.random() * palabras.length);
            str += palabras[indice];
        }
        return str;
    }
}