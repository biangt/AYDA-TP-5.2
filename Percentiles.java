import java.util.Random;

public class Percentiles {
    
    // N = 10 millones de datos. ADVERTENCIA: Bubble Sort será INVIBLE con este valor.
    private static final int N = 10000000; 
    private static final int MEDIANA_K = N / 2; // Índice de la Mediana (p50)
    
    // Contadores para medir el rendimiento
    private static long comparaciones = 0;
    private static long swaps = 0;

    public static void main(String[] args) {
        
        // Generar datos aleatorios en el rango [0, 10.000.000)

        int[] datosOriginales = generarDatosAleatorios(N);
        System.out.println("Datos generados: N = " + N + " elementos.");

        // ---------------------------------------------------------------------
        // 1. Merge Sort (O(n log n))
        // ---------------------------------------------------------------------
        int[] datosMerge = datosOriginales.clone(); 
        medirOrdenamientoCompleto(datosMerge);

        // ---------------------------------------------------------------------
        // 2. QuickSelect (Reduce y Conquistarás O(n)) - Lomuto
        // ---------------------------------------------------------------------
        int[] datosLomuto = datosOriginales.clone();
        medirQuickSelect(datosLomuto, MEDIANA_K, "Lomuto");

        // ---------------------------------------------------------------------
        // 3. QuickSelect (Reduce y Conquistarás O(n)) - Hoare
        // ---------------------------------------------------------------------
        int[] datosHoare = datosOriginales.clone();
        medirQuickSelect(datosHoare, MEDIANA_K, "Hoare");

        // ---------------------------------------------------------------------
        // 4. Bubble Sort (Fuerza Bruta: O(n^2))
        // ---------------------------------------------------------------------
        
        medirBubbleSort(datosOriginales.clone()); 
        
        System.out.println("\n--- ANÁLISIS DEL RENDIMIENTO ---");
        System.out.println("El Bubble Sort (Fuerza Bruta O(n^2)) fue excluido de la ejecución para N=10^7 \npor ser inviable (el tiempo de ejecución estimado es de horas/días).");
        System.out.println("Su análisis se basa en la complejidad teórica (O(n^2)) para demostrar la ineficiencia.");
    }

    // =========================================================================
    //  FUNCIONALIDADES DE MEDICIÓN Y REPORTE
    // =========================================================================
    
    private static void resetContadores() {
        comparaciones = 0;
        swaps = 0;
    }

    private static void medirOrdenamientoCompleto(int[] arr) {
        System.out.println("\n--- 1. Merge Sort ---");
        resetContadores();
        long inicio = System.currentTimeMillis();
        
        mergeSort(arr, 0, arr.length - 1);
        
        long fin = System.currentTimeMillis();
        reportarResultado("Merge Sort", arr[MEDIANA_K], (fin - inicio));
    }

    private static void medirQuickSelect(int[] arr, int k, String particion) {
        System.out.println("\n--- 2. QuickSelect - " + particion + " ---");
        resetContadores();
        long inicio = System.currentTimeMillis();
        
        int mediana = quickSelect(arr, 0, arr.length - 1, k, particion);
        
        long fin = System.currentTimeMillis();
        reportarResultado("QuickSelect con " + particion, mediana, (fin - inicio));
    }
    
    private static void medirBubbleSort(int[] arr) {
        System.out.println("\n--- 3. Bubble Sort ---");
        resetContadores();
        long inicio = System.currentTimeMillis();
        
        // Esta ejecución será muy larga para N grande
        bubbleSort(arr); 
        
        long fin = System.currentTimeMillis();
        reportarResultado("Bubble Sort", arr[MEDIANA_K], (fin - inicio));
    }
    
    private static void reportarResultado(String nombre, int valor, long tiempo) {
        System.out.println("  Algoritmo: " + nombre);
        System.out.println("  Mediana (k=" + MEDIANA_K + ") encontrada: " + valor);
        System.out.printf("  Tiempo: %d ms (%.2f segundos)\n", tiempo, tiempo / 1000.0);
        System.out.println("  Comparaciones: " + comparaciones);
        System.out.println("  Swaps: " + swaps);
        System.out.println("  Memoria: O(n) Espacial (Temporal para Merge Sort / Stack para QuickSelect).");
    }

    // =========================================================================
    //  IMPLEMENTACIÓN DE ALGORITMOS
    // =========================================================================

    // --- QUICKSELECT (REDUCE Y CONQUISTARÁS) ---
    public static int quickSelect(int[] arr, int p, int r, int k, String tipoParticion) {
        if (p == r) {
            return arr[p];
        }

        int q; 
        if (tipoParticion.equals("Lomuto")) {
            q = partitionLomuto(arr, p, r);
        } else { // Hoare
            q = partitionHoare(arr, p, r);
        }

        comparaciones++; 
        if (q == k) {
            return arr[q];
        } 
        else if (k < q) {
            return quickSelect(arr, p, q - 1, k, tipoParticion);
        } 
        else {
            return quickSelect(arr, q + 1, r, k, tipoParticion);
        }
    }

    // --- PARTICIÓN DE LOMUTO ---
    private static int partitionLomuto(int[] arr, int p, int r) {
        int pivote = arr[r];
        int i = p - 1;
        
        for (int j = p; j < r; j++) {
            comparaciones++; 
            if (arr[j] <= pivote) {
                i++;
                swap(arr, i, j);
            }
        }
        swap(arr, i + 1, r); 
        return i + 1;
    }

    // --- PARTICIÓN DE HOARE ---
    private static int partitionHoare(int[] arr, int p, int r) {
        int pivote = arr[p];
        int i = p - 1;
        int j = r + 1;
        
        while (true) {
            do {
                i++;
                comparaciones++; 
            } while (arr[i] < pivote);

            do {
                j--;
                comparaciones++;
            } while (arr[j] > pivote);

            if (i >= j) {
                return j; 
            }
            swap(arr, i, j);
        }
    }

    // --- MERGE SORT (DIVIDIR Y CONQUISTARÁS) ---
    public static void mergeSort(int[] arr, int p, int r) {
        if (p < r) {
            int q = (p + r) / 2;
            mergeSort(arr, p, q);
            mergeSort(arr, q + 1, r);
            merge(arr, p, q, r);
        }
    }

    private static void merge(int[] arr, int p, int q, int r) {
        int n1 = q - p + 1;
        int n2 = r - q;

        int[] L = new int[n1];
        int[] R = new int[n2];

        for (int i = 0; i < n1; ++i) L[i] = arr[p + i];
        for (int j = 0; j < n2; ++j) R[j] = arr[q + 1 + j];

        int i = 0, j = 0;
        int k = p;
        while (i < n1 && j < n2) {
            comparaciones++; 
            if (L[i] <= R[j]) {
                arr[k] = L[i];
                i++;
            } else {
                arr[k] = R[j];
                j++;
            }
            k++;
        }

        while (i < n1) { arr[k++] = L[i++]; }
        while (j < n2) { arr[k++] = R[j++]; }
    }

    // --- BUBBLE SORT (FUERZA BRUTA O(n^2)) ---
    public static void bubbleSort(int[] arr) {
        // La implementación más simple de Bubble Sort
        for (int i = 0; i < arr.length - 1; i++) {
            for (int j = 0; j < arr.length - 1 - i; j++) {
                comparaciones++;
                if (arr[j] > arr[j + 1]) {
                    swap(arr, j, j + 1);
                }
            }
        }
    }

    // --- AUXILIARES ---
    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
        swaps++;
    }
    
    private static int[] generarDatosAleatorios(int size) {
        int[] arr = new int[size];
        Random rnd = new Random();
        for (int i = 0; i < size; i++) {
            arr[i] = rnd.nextInt(10000000); 
        }
        return arr;
    }
}