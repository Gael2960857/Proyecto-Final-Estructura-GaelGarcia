package proyectofinalestructuragaelgarcia;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CopyOnWriteArrayList;
public class ProyectoFinalEstructuraGaelGarcia {
     public static volatile boolean ejecutar = true;
    static class Resultado implements Comparable<Resultado> {
        String algoritmo;
        String estructura;
        int coleccionesOrdenadas;
        long tiempoTotalMs;

        public Resultado(String algoritmo, String estructura) {
            this.algoritmo = algoritmo;
            this.estructura = estructura;
            this.coleccionesOrdenadas = 0;
            this.tiempoTotalMs = 0;
        }

        public synchronized void agregarEjecucion(long duracionMs) {
            this.coleccionesOrdenadas++;
            this.tiempoTotalMs += duracionMs;
        }

        public double obtenerPromedio() {
            return coleccionesOrdenadas == 0 ? 0 : (double) tiempoTotalMs / coleccionesOrdenadas;
        }

        @Override
        public int compareTo(Resultado o) {
            if (this.coleccionesOrdenadas != o.coleccionesOrdenadas) {
                return o.coleccionesOrdenadas - this.coleccionesOrdenadas;
            }
            return Double.compare(this.obtenerPromedio(), o.obtenerPromedio());
        }

        @Override
        public String toString() {
            return String.format("%-15s %-12s | %-10d | %-15.4f ms", 
                algoritmo, estructura, coleccionesOrdenadas, obtenerPromedio());
        }
    }

    static List<Resultado> resultadosGlobales = new CopyOnWriteArrayList<>();
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("===== SISTEMA DE EVALUACIÓN DE ALGORITMOS CONCURRENTES =====");
        System.out.println("Seleccione el escenario de prueba:");
        System.out.println("1. 100 elementos (Rango normal 0-1M)");
        System.out.println("2. 50,000 elementos (Rango normal 0-1M)");
        System.out.println("3. 100,000 elementos (Rango normal 0-1M)");
        System.out.println("4. 100,000 elementos (Rango restringido 1-5)");
        System.out.print("Opción: ");
        int opcionEscenario = scanner.nextInt();

        @SuppressWarnings("UnusedAssignment")
        int cantidad = 0;
        int rangoMin = 0;
        int rangoMax = Generador.RANGO_MAXIMO_NORMAL;

        switch (opcionEscenario) {
            case 1 -> cantidad = 100;
            case 2 -> cantidad = 50_000;
            case 3 -> cantidad = 100_000;
            case 4 -> {
                cantidad = 100_000;
                rangoMin = 1;
                rangoMax = Generador.RANGO_PEQUENO;
            }
            default -> {
                System.out.println("Opción inválida. Saliendo.");
                return;
            }
        }

        // --- NUEVA SECCIÓN: Selección de Estructura ---
        System.out.println("\nSeleccione la estructura de datos a evaluar:");
        System.out.println("1. Arreglos (int[])");
        System.out.println("2. ArrayLists (ArrayList<Integer>)");
        System.out.println("3. Ambos (Ejecución simultánea)");
        System.out.print("Opción: ");
        int opcionEstructura = scanner.nextInt();

        if (opcionEstructura < 1 || opcionEstructura > 3) {
            System.out.println("Opción de estructura inválida. Saliendo.");
            return;
        }

        System.out.print("\nIngrese el tiempo total de ejecución (segundos): ");
        int segundos = scanner.nextInt();

        System.out.println("\n🚀 Iniciando hilos de ordenamiento...");
        System.out.printf("📋 Escenario: %,d elementos. Tiempo límite: %d segundos.\n\n", cantidad, segundos);

        List<Thread> hilos = new ArrayList<>();

        if (opcionEstructura == 1 || opcionEstructura == 3) {
            hilos.add(crearHilo("Burbuja", "Arreglo", cantidad, rangoMin, rangoMax, MetodosArreglo::burbujaArreglo));
            hilos.add(crearHilo("Seleccion", "Arreglo", cantidad, rangoMin, rangoMax, MetodosArreglo::seleccionArreglo));
            hilos.add(crearHilo("Insercion", "Arreglo", cantidad, rangoMin, rangoMax, MetodosArreglo::insercionArreglo));
            hilos.add(crearHilo("Shell", "Arreglo", cantidad, rangoMin, rangoMax, MetodosArreglo::shellArreglo));
            hilos.add(crearHilo("Merge", "Arreglo", cantidad, rangoMin, rangoMax, MetodosArreglo::mergeArreglo));
            hilos.add(crearHilo("Quick", "Arreglo", cantidad, rangoMin, rangoMax, MetodosArreglo::quickArreglo));
        }

        if (opcionEstructura == 2 || opcionEstructura == 3) {
            hilos.add(crearHiloLista("Burbuja", "ArrayList", cantidad, rangoMin, rangoMax, MetodosArrayList::burbujaArrayList));
            hilos.add(crearHiloLista("Seleccion", "ArrayList", cantidad, rangoMin, rangoMax, MetodosArrayList::seleccionArrayList));
            hilos.add(crearHiloLista("Insercion", "ArrayList", cantidad, rangoMin, rangoMax, MetodosArrayList::insercionArrayList));
            hilos.add(crearHiloLista("Shell", "ArrayList", cantidad, rangoMin, rangoMax, MetodosArrayList::shellArrayList));
            hilos.add(crearHiloLista("Merge", "ArrayList", cantidad, rangoMin, rangoMax, MetodosArrayList::mergeArrayList));
            hilos.add(crearHiloLista("Quick", "ArrayList", cantidad, rangoMin, rangoMax, MetodosArrayList::quickArrayList));
        }

        // Iniciar todos los hilos seleccionados
        for (Thread t : hilos) t.start();

        try {
            Thread.sleep(segundos * 1000L);
        } catch (InterruptedException e) {
        }

        ejecutar = false;
        System.out.println("🛑 Tiempo agotado. Esperando finalización de procesos activos...");

        for (Thread t : hilos) {
            try {
                t.join();
            } catch (InterruptedException e) {
            }
        }

        mostrarResultados(opcionEscenario);
    }

    interface SorterArreglo { void ordenar(int[] arr); }
    interface SorterLista { void ordenar(ArrayList<Integer> list); }

    private static Thread crearHilo(String nombre, String tipo, int n, int min, int max, SorterArreglo metodo) {
        Resultado res = new Resultado(nombre, tipo);
        resultadosGlobales.add(res);
        return new Thread(() -> {
            while (ejecutar) {
                int[] datos = Generador.generarArray(n, min, max);
                long inicio = System.currentTimeMillis();
                metodo.ordenar(datos);
                long fin = System.currentTimeMillis();
                res.agregarEjecucion(fin - inicio);
            }
        });
    }

    private static Thread crearHiloLista(String nombre, String tipo, int n, int min, int max, SorterLista metodo) {
        Resultado res = new Resultado(nombre, tipo);
        resultadosGlobales.add(res);
        return new Thread(() -> {
            while (ejecutar) {
                ArrayList<Integer> datos = Generador.generarArrayList(n, min, max);
                long inicio = System.currentTimeMillis();
                metodo.ordenar(datos);
                long fin = System.currentTimeMillis();
                res.agregarEjecucion(fin - inicio);
            }
        });
    }

    private static void mostrarResultados(int escenario) {
        Collections.sort(resultadosGlobales);
        System.out.println("\n📊 RESULTADOS DE RENDIMIENTO");
        System.out.println("=========================================================================");
        System.out.printf("%-15s %-12s | %-10s | %-15s\n", "Algoritmo", "Estructura", "Ordenados", "Tiempo Promedio");
        System.out.println("-------------------------------------------------------------------------");
        for (Resultado r : resultadosGlobales) {
            System.out.println(r);
        }
        System.out.println("=========================================================================");
    }
}
