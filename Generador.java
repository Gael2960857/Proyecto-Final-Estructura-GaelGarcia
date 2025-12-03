package proyectofinalestructuragaelgarcia;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
public class Generador {
    // Generador de números aleatorios compartido
    private static final Random generador = new Random();

    // Constantes para rangos
    public static final int RANGO_MAXIMO_NORMAL = 1_000_000;
    public static final int RANGO_PEQUENO = 5;

    public static int[] generarArray(int tamano, int rangoMin, int rangoMax) {
        int[] arreglo = new int[tamano];
        int rango = rangoMax - rangoMin + 1;
        for (int i = 0; i < tamano; i++) {
            arreglo[i] = generador.nextInt(rango) + rangoMin;
        }
        return arreglo;
    }

    public static ArrayList<Integer> generarArrayList(int tamano, int rangoMin, int rangoMax) {
        ArrayList<Integer> lista = new ArrayList<>(tamano);
        int rango = rangoMax - rangoMin + 1;
        for (int i = 0; i < tamano; i++) {
            lista.add(generador.nextInt(rango) + rangoMin);
        }
        return lista;
    }
}
