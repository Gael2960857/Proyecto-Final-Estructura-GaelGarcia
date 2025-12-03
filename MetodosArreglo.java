package proyectofinalestructuragaelgarcia;
import java.util.Arrays;

public class MetodosArreglo {
    
    // Generador para la selección de pivote aleatorio en QuickSort
    private static final java.util.Random RANDOM = new java.util.Random(); 

    // --- Métodos de ordenamiento O(n^2) ---
    public static void burbujaArreglo(int[] arreglo) {
        int n = arreglo.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (arreglo[j] > arreglo[j + 1]) {
                    int temporal = arreglo[j];
                    arreglo[j] = arreglo[j + 1];
                    arreglo[j + 1] = temporal;
                }
            }
        }
    }
    
    public static void seleccionArreglo(int[] arreglo) {
        int n = arreglo.length;
        for (int i = 0; i < n - 1; i++) {
            int indiceMinimo = i;
            for (int j = i + 1; j < n; j++) {
                if (arreglo[j] < arreglo[indiceMinimo]) {
                    indiceMinimo = j;
                }
            }
            if (indiceMinimo != i) {
                int temporal = arreglo[i];
                arreglo[i] = arreglo[indiceMinimo];
                arreglo[indiceMinimo] = temporal;
            }
        }
    }
    
    public static void insercionArreglo(int[] arreglo) {
        int n = arreglo.length;
        for (int i = 1; i < n; i++) {
            int llave = arreglo[i];
            int j = i - 1;
            while (j >= 0 && arreglo[j] > llave) {
                arreglo[j + 1] = arreglo[j];
                j = j - 1;
            }
            arreglo[j + 1] = llave;
        }
    }
    
    // --- Métodos de ordenamiento O(n log n) o n-logarítmico ---
    public static void shellArreglo(int[] arreglo) {
        int n = arreglo.length;
        int intervalo = n / 2; 
        while (intervalo > 0) {
            for (int i = intervalo; i < n; i++) {
                int llave = arreglo[i];
                int j = i;
                while (j >= intervalo && arreglo[j - intervalo] > llave) {
                    arreglo[j] = arreglo[j - intervalo];
                    j -= intervalo;
                }
                arreglo[j] = llave;
            }
            intervalo /= 2; 
        }
    }
    
    public static void mergeArreglo(int[] arreglo) {
        if (arreglo.length < 2) {
            return; 
        }
        int medio = arreglo.length / 2;
        int[] izquierda = Arrays.copyOfRange(arreglo, 0, medio);
        int[] derecha = Arrays.copyOfRange(arreglo, medio, arreglo.length);

        mergeArreglo(izquierda);
        mergeArreglo(derecha);
        fusionarArreglo(arreglo, izquierda, derecha);
    }

    private static void fusionarArreglo(int[] arreglo, int[] izquierda, int[] derecha) {
        int tamanoIzquierda = izquierda.length;
        int tamanoDerecha = derecha.length;
        int i = 0, j = 0, k = 0;
        while (i < tamanoIzquierda && j < tamanoDerecha) {
            if (izquierda[i] <= derecha[j]) {
                arreglo[k++] = izquierda[i++];
            } else {
                arreglo[k++] = derecha[j++];
            }
        }
        while (i < tamanoIzquierda) {
            arreglo[k++] = izquierda[i++];
        }
        while (j < tamanoDerecha) {
            arreglo[k++] = derecha[j++];
        }
    }  
    
    // Método de utilidad para intercambiar elementos
    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    public static void quickArreglo(int[] arreglo) {
        if (arreglo == null || arreglo.length == 0) {
            return;
        }
        quickArregloRecursivo(arreglo, 0, arreglo.length - 1);
    }

    private static void quickArregloRecursivo(int[] arreglo, int bajo, int alto) {
        // Se ejecuta siempre que el sub-arreglo tenga al menos 2 elementos
        if (bajo < alto) {
            // Usa el particionamiento de 3 vías (Three-Way Partition)
            int[] limites = particionarArreglo3Vias(arreglo, bajo, alto);
            int lt = limites[0]; // Índice del primer elemento igual al pivote
            int gt = limites[1]; // Índice del último elemento igual al pivote

            // Ordena recursivamente solo la sub-lista izquierda (< pivote)
            quickArregloRecursivo(arreglo, bajo, lt - 1);
            // Ordena recursivamente solo la sub-lista derecha (> pivote)
            quickArregloRecursivo(arreglo, gt + 1, alto);
        }
    }

    /**
     * Implementa el Particionamiento de Tres Vías (Dijkstra) para QuickSort.
     * Esto es crucial para manejar eficientemente arreglos con muchos duplicados
     * y evitar StackOverflowError.
     * Divide el arreglo en tres zonas: < pivote, = pivote, > pivote.
     * @return un arreglo de dos enteros [lt, gt] que definen los límites
     * del grupo de elementos iguales al pivote.
     */
    private static int[] particionarArreglo3Vias(int[] arreglo, int bajo, int alto) {
        // 1. Selección y movimiento del pivote aleatorio para robustez
        int indiceAleatorio = bajo + RANDOM.nextInt(alto - bajo + 1);
        swap(arreglo, indiceAleatorio, alto);
        
        int pivote = arreglo[alto]; 
        
        int lt = bajo; // Puntero 'less than' (donde empieza el grupo = pivote)
        int gt = alto; // Puntero 'greater than' (donde termina el grupo = pivote)
        int i = bajo;  // Puntero de escaneo
        
        while (i <= gt) {
            if (arreglo[i] < pivote) {
                // Elemento menor: Se intercambia con el inicio del grupo =
                swap(arreglo, lt++, i++);
            } else if (arreglo[i] > pivote) {
                // Elemento mayor: Se intercambia con el fin del grupo = (gt)
                // i no avanza porque el elemento traído de 'gt' debe ser revisado
                swap(arreglo, i, gt--); 
            } else {
                // Elemento igual: i simplemente avanza al siguiente
                i++;
            }
        }
        
        return new int[]{lt, gt};
    }
}