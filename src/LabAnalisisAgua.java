import LabAnalisisAgua.etapa1.*;
import LabAnalisisAgua.etapa2.*;
import java.util.concurrent.CountDownLatch;
import java.util.Arrays;
import java.util.concurrent.ArrayBlockingQueue;

public class LabAnalisisAgua {
    public static Muestra[] generarLote(ArrayBlockingQueue<Muestra> muestras, int loteSize) {
        Muestra[] lote = new Muestra[loteSize];
        try {
            for (int i = 0; i < loteSize; i++) {
                lote[i] = muestras.take();
            }
        } catch (InterruptedException e) {}
        return lote;
    }

    public static void etapaUno(int R, int M, int T, int C, ArrayBlockingQueue<Muestra> muestrasEtiquetadas) throws InterruptedException {
        ArrayBlockingQueue<Muestra> bufferMuestras = new ArrayBlockingQueue<>(C); // Cola/buffer entre Recolectores y Tecnicos
        CountDownLatch finRecoleccion = new CountDownLatch(R); // Indica cuando los recolectores terminaron para insertar las muestras veneno.
        final Muestra MUESTRA_POISON = new Muestra("FIN", -1); // Muestra veneno cte.

        Thread[] recolectores = new Thread[R]; // Arreglo contenedor de hilos recolectores
        Thread[] tecnicos = new Thread[T]; // Arreglo contenedor de hilos tecnicos

        /* Creación de hilos recolectores */
        for (int i = 0; i < R; i++) {
            recolectores[i] = new Thread(new Recolector("R" + (i + 1), bufferMuestras, M, finRecoleccion));
        }

        /* Creacion de hilos tecnicos */
        for (int i = 0; i < T; i++){ 
            tecnicos[i] = new Thread(new Tecnico("T" + (i + 1), bufferMuestras, muestrasEtiquetadas));
        }

        /* Inicialización de hilos recolectores */
        for (int i = 0; i < R; i++) {
            recolectores[i].start();
        }

        /* Inicialización de hilos tecnicos */
        for (int i = 0; i < T; i++){ 
            tecnicos[i].start();
        }

        finRecoleccion.await();

        System.out.println("Los recolectores finalizaron su jornada");

        /* Inserción de muestras veneno para finalización de hilos técnicos */
        for (int i = 1; i <= T; i++) {
            bufferMuestras.put(MUESTRA_POISON);
        }

        for (int i = 0; i < T; i++) {
            tecnicos[i].join();
        }

        System.out.println("Los técnicos finalizaron su jornada");
    }
    public static void main(String[] args) throws Exception {
        /* ETAPA 1 */
        final int R, M, T, C; // Cant. de Recolectores, Muestras p/recolector, Tecnicos y Capacidad del almacenamiento refrigerado
        R = 5; M = 10; T = 4; C = 25;
        ArrayBlockingQueue<Muestra> muestrasEtiquetadas = new ArrayBlockingQueue<>(R*M); // Cola/buffer donde los tecnicos dejan las muestras listas
        final int LOTE_SIZE = 4; // Tamaño de los lotes que reciben los especialistas
        final int E = 4; // Cantidad de estaciones de analisis

        try {
            etapaUno(R, M, T, C, muestrasEtiquetadas);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Creacion de lotes a partir de las muestras preparadas
        int cantLotes = (int) (muestrasEtiquetadas.size()/LOTE_SIZE);
        int muestrasRestantes = muestrasEtiquetadas.size() % LOTE_SIZE;
        if (muestrasRestantes != 0) { // En caso de que no sea redondo, debe haber un lote mas que sea mas chiquito con las muestras restantes
            cantLotes++;
        }
        Muestra[][] lotes = new Muestra[cantLotes][];
        for (int i = 0; i < cantLotes-1; i++) { // Generaacion de lotes
            lotes[i] = generarLote(muestrasEtiquetadas, LOTE_SIZE);
        }
        if (muestrasRestantes == 0) {
            // Si el tamaño de los lotes es justo, se crea un lote mas con normalidad.
            lotes[cantLotes-1] = generarLote(muestrasEtiquetadas, LOTE_SIZE);
        } else {
            // Si sobran muestras, se crea un lote mas pequeño.
            lotes[cantLotes-1] = generarLote(muestrasEtiquetadas, muestrasRestantes);
        }

        // Distribucion de los lotes generados
        Estacion[] estaciones = new Estacion[E];
        for (int i = 0; i < E; i++) {
            // estaciones[i] = new Estacion();
        }
        int i, j;
        i = j = 0;
        while (i < lotes.length) {
            estaciones[j].agregarLote(lotes[i]);
            i++;
            j = (j + 1) % estaciones.length;
        }

        Muestra[][] lotesPrueba = estaciones[0].getLotes();
        System.out.println(Arrays.toString(lotesPrueba));

        /**
         * PARAMETRIZAR CORRECTAMENTE LA CLASE LISTA
         * HACER QUE LA CLASE LISTA TENGA EXCLUSION MUTUA
         * CAMBIAR TODAS LAS MATRICES EN ESTACION POR LISTAS DE LISTAS
         * POR CADA NUEVO LOTE, SE DEBE AGREGAR A LA MATRIZ DE CONDICIONES, UNA LISTA DE CONDICIONES QUE REPRESENTA EL
         * ESTA DE DISPONIBILIDAD DEL LOTE.
         */
    }
}
