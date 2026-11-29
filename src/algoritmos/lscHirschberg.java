package algoritmos;

import java.util.Arrays;

public class lscHirschberg {

    public static String metodoLcsDivide(char[] str1Array, char[] str2Array) {
        int n = str1Array.length;
        int m = str2Array.length;

        if (n == 0 || m == 0) {
            return "";
        }

        if (n == 1) {
            for (int j = 0; j < m; j++) {
                if (str2Array[j] == str1Array[0]) {
                    return String.valueOf(str1Array[0]);
                }
            }
            return "";
        }

        int mitad = n / 2;
        char[] a1 = Arrays.copyOfRange(str1Array, 0, mitad);
        char[] a2 = Arrays.copyOfRange(str1Array, mitad, n);


        int[] izquierda = ultimaFila(a1, str2Array);
        int[] derecha = ultimaFila(invertir(a2), invertir(str2Array));

        int mejorK = 0;
        int mejorSuma = -1;
        for (int k = 0; k <= m; k++) {
            int suma = izquierda[k] + derecha[m - k];
            if (suma > mejorSuma) {
                mejorSuma = suma;
                mejorK = k;
            }
        }

        char[] b1 = Arrays.copyOfRange(str2Array, 0, mejorK);
        char[] b2 = Arrays.copyOfRange(str2Array, mejorK, m);

        return metodoLcsDivide(a1, b1) + metodoLcsDivide(a2, b2);
    }

    private static int[] ultimaFila(char[] a, char[] b) {
        int m = b.length;
        int[] anterior = new int[m + 1];
        int[] actual = new int[m + 1];

        for (int i = 1; i <= a.length; i++) {
            actual[0] = 0;
            for (int j = 1; j <= m; j++) {
                if (a[i - 1] == b[j - 1]) {
                    actual[j] = anterior[j - 1] + 1;
                } else {
                    actual[j] = Math.max(anterior[j], actual[j - 1]);
                }
            }

            int[] temp = anterior;
            anterior = actual;
            actual = temp;
        }
        return anterior;
    }

    private static char[] invertir(char[] array) {
        char[] invertido = new char[array.length];
        for (int i = 0; i < array.length; i++) {
            invertido[i] = array[array.length - 1 - i];
        }
        return invertido;
    }
}