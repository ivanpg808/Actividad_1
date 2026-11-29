public class Main {

    public static final int LONGITUD_CADENA = 10;

    public static lcsRecursiva lcsRecursiva = new lcsRecursiva();

    public static Cadena cadenas = new Cadena();
    public static void main(String[] args) {

        char[] str1Array = cadenas.generarCadena(LONGITUD_CADENA).toCharArray();
        char[] str2Array = cadenas.generarCadena(LONGITUD_CADENA).toCharArray();

        String lcs = lcsRecursiva.metodoLcsRecursiva(str1Array, str2Array, str1Array.length, str2Array.length);

        System.out.println(lcs);
    }
}
