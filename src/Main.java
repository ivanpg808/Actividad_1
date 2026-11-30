import algoritmos.lcsRecursiva;
import algoritmos.lscHirschberg;
import algoritmos.lscTabular;
import utilidades.Cadena;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.lang.management.ThreadMXBean;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;

public class Main {

    private static final int[] LONGITUDES_PEQUENAS = {4, 6, 8, 10, 12, 13};
    private static final int[] LONGITUDES_GRANDES = {100, 500, 1000, 2000, 5000};
    private static final int REPETICIONES = 5;
    private static final long TIEMPO_MINIMO_NS = 200_000_000L;
    private static final String FICHERO_CSV = "resultados/resultados.csv";

    private static final ThreadMXBean CPU = ManagementFactory.getThreadMXBean();
    private static final List<MemoryPoolMXBean> ZONAS_HEAP = new ArrayList<>();

    private static final lcsRecursiva recursiva = new lcsRecursiva();
    private static final Cadena cadena = new Cadena();

    private static final BiFunction<char[], char[], String> RECURSIVA =
            (a, b) -> recursiva.metodoLcsRecursiva(a, b, a.length, b.length);
    private static final BiFunction<char[], char[], String> HIRSCHBERG = lscHirschberg::metodoLcsDivide;
    private static final BiFunction<char[], char[], String> TABULAR = lscTabular::metodoLcsTabular;

    private static class Medida {
        double tiempoMs;
        double memoriaKb;
        int longitudLcs;
    }

    public static void main(String[] args) throws IOException {
        for (MemoryPoolMXBean zona : ManagementFactory.getMemoryPoolMXBeans()) {
            if (zona.getType() == MemoryType.HEAP) {
                ZONAS_HEAP.add(zona);
            }
        }

        if (!CPU.isCurrentThreadCpuTimeSupported()) {
            System.out.println("Esta JVM no permite medir el tiempo de CPU.");
            return;
        }
        CPU.setThreadCpuTimeEnabled(true);

        new File(FICHERO_CSV).getParentFile().mkdirs();

        try (PrintWriter csv = new PrintWriter(FICHERO_CSV)) {
            csv.println("experimento,longitud,algoritmo,tiempo_cpu_ms,memoria_kb,longitud_lcs");

            System.out.println();
            System.out.println("EXPERIMENTO 1: cadenas pequenas (las tres versiones)");
            imprimirCabecera();
            for (int longitud : LONGITUDES_PEQUENAS) {
                char[] a = cadena.generarCadena(longitud).toCharArray();
                char[] b = cadena.generarCadena(longitud).toCharArray();

                Medida mA = medir(RECURSIVA, a, b);
                Medida mB = medir(HIRSCHBERG, a, b);
                Medida mC = medir(TABULAR, a, b);

                imprimirFila(longitud, mA, mB, mC);
                guardar(csv, 1, longitud, "A_recursiva", mA);
                guardar(csv, 1, longitud, "B_hirschberg", mB);
                guardar(csv, 1, longitud, "C_tabular", mC);
            }

            System.out.println();
            System.out.println("EXPERIMENTO 2: cadenas grandes (Hirschberg y tabular)");
            imprimirCabecera();
            for (int longitud : LONGITUDES_GRANDES) {
                char[] a = cadena.generarCadena(longitud).toCharArray();
                char[] b = cadena.generarCadena(longitud).toCharArray();

                Medida mB = medir(HIRSCHBERG, a, b);
                Medida mC = medir(TABULAR, a, b);

                imprimirFila(longitud, null, mB, mC);
                guardar(csv, 2, longitud, "B_hirschberg", mB);
                guardar(csv, 2, longitud, "C_tabular", mC);
            }
        }

        System.out.println();
        System.out.println("Resultados guardados en " + FICHERO_CSV);
    }

    private static Medida medir(BiFunction<char[], char[], String> algoritmo, char[] a, char[] b) {
        double tiempoTotal = 0;
        long memoriaTotal = 0;
        String lcs = "";

        for (int r = 0; r < REPETICIONES; r++) {
            System.gc();
            for (MemoryPoolMXBean zona : ZONAS_HEAP) {
                zona.resetPeakUsage();
            }
            long memoriaAntes = memoriaUsada();
            lcs = algoritmo.apply(a, b);
            long memoriaMaxima = memoriaMaximaUsada();
            memoriaTotal += Math.max(0, memoriaMaxima - memoriaAntes);

            int veces = 1;
            while (true) {
                long inicio = CPU.getCurrentThreadCpuTime();
                for (int k = 0; k < veces; k++) {
                    algoritmo.apply(a, b);
                }
                long transcurrido = CPU.getCurrentThreadCpuTime() - inicio;
                if (transcurrido >= TIEMPO_MINIMO_NS) {
                    tiempoTotal += transcurrido / (double) veces;
                    break;
                }
                veces *= 2;
            }
        }

        Medida m = new Medida();
        m.tiempoMs = tiempoTotal / REPETICIONES / 1_000_000.0;
        m.memoriaKb = memoriaTotal / (double) REPETICIONES / 1024.0;
        m.longitudLcs = lcs.length();
        return m;
    }

    private static long memoriaUsada() {
        long total = 0;
        for (MemoryPoolMXBean zona : ZONAS_HEAP) {
            total += zona.getUsage().getUsed();
        }
        return total;
    }

    private static long memoriaMaximaUsada() {
        long total = 0;
        for (MemoryPoolMXBean zona : ZONAS_HEAP) {
            total += zona.getPeakUsage().getUsed();
        }
        return total;
    }

    private static void imprimirCabecera() {
        String linea = "--------------------------------------------------------------------------------------------";
        System.out.println(linea);
        System.out.printf("%-9s | %-21s | %-21s | %-21s | %s%n",
                "Longitud", "A recursiva", "B Hirschberg", "C tabular", "LCS");
        System.out.printf("%-9s | %-21s | %-21s | %-21s | %s%n",
                "", "CPU ms / mem KB", "CPU ms / mem KB", "CPU ms / mem KB", "");
        System.out.println(linea);
    }

    private static void imprimirFila(int longitud, Medida mA, Medida mB, Medida mC) {
        String columnaA = (mA == null) ? "no se ejecuta" : formatear(mA);

        boolean coinciden = mB.longitudLcs == mC.longitudLcs
                && (mA == null || mA.longitudLcs == mB.longitudLcs);
        String comprobacion = mC.longitudLcs + (coinciden ? " (OK)" : " (ERROR: no coinciden)");

        System.out.printf("%-9d | %-21s | %-21s | %-21s | %s%n",
                longitud, columnaA, formatear(mB), formatear(mC), comprobacion);
    }

    private static String formatear(Medida m) {
        return String.format("%.4f / %.1f", m.tiempoMs, m.memoriaKb);
    }

    private static void guardar(PrintWriter csv, int experimento, int longitud, String algoritmo, Medida m) {
        csv.println(String.format(Locale.ROOT, "%d,%d,%s,%.6f,%.2f,%d",
                experimento, longitud, algoritmo, m.tiempoMs, m.memoriaKb, m.longitudLcs));
    }
}
