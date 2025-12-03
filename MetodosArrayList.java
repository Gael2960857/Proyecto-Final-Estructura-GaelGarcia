package proyectofinalestructuragaelgarcia;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MetodosArrayList {
    
    // Generador para la selección de pivote aleatorio en QuickSort
    private static final java.util.Random RANDOM = new java.util.Random(); 

    // --- Métodos de ordenamiento O(n^2) ---
    public static void burbujaArrayList(ArrayList<Integer> lista) {
        int n = lista.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (lista.get(j) > lista.get(j + 1)) {
                    Integer temporal = lista.get(j);
                    lista.set(j, lista.get(j + 1));
                    lista.set(j + 1, temporal);
                }
            }
        }
    }

    public static void seleccionArrayList(ArrayList<Integer> lista) {
        int n = lista.size();
        for (int i = 0; i < n - 1; i++) {
            int indiceMinimo = i;
            for (int j = i + 1; j < n; j++) {
                if (lista.get(j) < lista.get(indiceMinimo)) {
                    indiceMinimo = j;
                }
            }
            if (indiceMinimo != i) {
                Collections.swap(lista, i, indiceMinimo);
            }
        }
    }

    public static void insercionArrayList(ArrayList<Integer> lista) {
        int n = lista.size();
        for (int i = 1; i < n; i++) {
            int llave = lista.get(i);
            int j = i - 1;
            while (j >= 0 && lista.get(j) > llave) {
                lista.set(j + 1, lista.get(j));
                j = j - 1;
            }
            lista.set(j + 1, llave);
        }
    }
    
    // --- Métodos de ordenamiento O(n log n) o n-logarítmico ---
    public static void shellArrayList(ArrayList<Integer> lista) {
        int n = lista.size();
        int intervalo = n / 2; 
        while (intervalo > 0) {
            for (int i = intervalo; i < n; i++) {
                int llave = lista.get(i);
                int j = i;
                while (j >= intervalo && lista.get(j - intervalo) > llave) {
                    lista.set(j, lista.get(j - intervalo));
                    j -= intervalo;
                }
                lista.set(j, llave);
            }
            intervalo /= 2; 
        }
    }
    
    public static void mergeArrayList(ArrayList<Integer> lista) {
        if (lista == null || lista.size() < 2) {
            return;
        }
        mergeArrayListRecursivo(lista, 0, lista.size() - 1);
    }

    private static void mergeArrayListRecursivo(ArrayList<Integer> lista, int inicio, int fin) {
        if (inicio < fin) {
            int medio = inicio + (fin - inicio) / 2;
            mergeArrayListRecursivo(lista, inicio, medio);
            mergeArrayListRecursivo(lista, medio + 1, fin);
            fusionarArrayList(lista, inicio, medio, fin);
        }
    }

    private static void fusionarArrayList(ArrayList<Integer> lista, int inicio, int medio, int fin) {
        List<Integer> izquierda = new ArrayList<>(lista.subList(inicio, medio + 1));
        List<Integer> derecha = new ArrayList<>(lista.subList(medio + 1, fin + 1));
        int i = 0, j = 0, k = inicio;
        while (i < izquierda.size() && j < derecha.size()) {
            if (izquierda.get(i) <= derecha.get(j)) {
                lista.set(k++, izquierda.get(i++));
            } else {
                lista.set(k++, derecha.get(j++));
            }
        }
        while (i < izquierda.size()) {
            lista.set(k++, izquierda.get(i++));
        }
        while (j < derecha.size()) {
            lista.set(k++, derecha.get(j++));
        }
    }
    
    public static void quickArrayList(ArrayList<Integer> lista) {
        if (lista == null || lista.size() < 2) {
            return;
        }
        quickArrayListRecursivo(lista, 0, lista.size() - 1);
    }

    private static void quickArrayListRecursivo(ArrayList<Integer> lista, int bajo, int alto) {
        if (bajo < alto) {
            // Usa el particionamiento de 3 vías (Three-Way Partition) para manejar duplicados
            int[] limites = particionarArrayList3Vias(lista, bajo, alto);
            int lt = limites[0]; // Índice del primer elemento igual al pivote
            int gt = limites[1]; // Índice del último elemento igual al pivote

            // Ordena recursivamente solo la sub-lista izquierda (< pivote)
            quickArrayListRecursivo(lista, bajo, lt - 1);
            // Ordena recursivamente solo la sub-lista derecha (> pivote)
            quickArrayListRecursivo(lista, gt + 1, alto);
        }
    }

    /**
     * Implementa el Particionamiento de Tres Vías (Dijkstra) para QuickSort en ArrayList.
     * Divide la lista en tres zonas: < pivote, = pivote, > pivote.
     * Esto es crucial para manejar duplicados masivos y evitar StackOverflowError.
     * @return un arreglo de dos enteros [lt, gt] que definen los límites
     * del grupo de elementos iguales al pivote.
     */
    private static int[] particionarArrayList3Vias(ArrayList<Integer> lista, int bajo, int alto) {
        // 1. Selección y movimiento del pivote aleatorio para robustez
        int indiceAleatorio = bajo + RANDOM.nextInt(alto - bajo + 1);
        Collections.swap(lista, indiceAleatorio, alto);
        
        int pivote = lista.get(alto); 
        
        int lt = bajo; // Puntero 'less than' (donde empieza el grupo = pivote)
        int gt = alto; // Puntero 'greater than' (donde termina el grupo = pivote)
        int i = bajo;  // Puntero de escaneo
        
        while (i <= gt) {
            if (lista.get(i) < pivote) {
                // Elemento menor: Se intercambia con el inicio del grupo =
                Collections.swap(lista, lt++, i++);
            } else if (lista.get(i) > pivote) {
                // Elemento mayor: Se intercambia con el fin del grupo = (gt)
                // i no avanza porque el elemento traído de 'gt' debe ser revisado
                Collections.swap(lista, i, gt--); 
            } else {
                // Elemento igual: i simplemente avanza al siguiente
                i++;
            }
        }
        
        // Al finalizar: [bajo...lt-1] < pivote | [lt...gt] = pivote | [gt+1...alto] > pivote
        
        // Retornar los límites del grupo igual al pivote
        return new int[]{lt, gt};
    }
}