import LabAnalisisAgua.etapa1.*;
import LabAnalisisAgua.etapa2.*;
import LabAnalisisAgua.etapa2.especialista.*;
import LabAnalisisAgua.etapa3.*;
import LabAnalisisAgua.auxiliares.Lista;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Exchanger;

public class LabAnalisisAgua {
    public static Lista<Muestra> generarLote(LinkedBlockingQueue<Muestra> muestras, int loteSize) {
        Lista<Muestra> lote = new Lista<>();
        try {
            for (int i = 1; i <= loteSize; i++) {
                lote.insertar(muestras.take(), i);
            }
        } catch (InterruptedException e) {
        }
        return lote;
    }

    public static void etapaUno(int R, int M, int T, int C, LinkedBlockingQueue<Muestra> muestrasEtiquetadas)
            throws InterruptedException {
        ArrayBlockingQueue<Muestra> bufferMuestras = new ArrayBlockingQueue<>(C); // Cola/buffer entre Recolectores y
                                                                                  // Tecnicos
        CountDownLatch finRecoleccion = new CountDownLatch(R); // Indica cuando los recolectores terminaron para
                                                               // insertar las muestras veneno.
        final Muestra MUESTRA_POISON = new Muestra("FIN", -1); // Muestra veneno cte.

        Thread[] recolectores = new Thread[R]; // Arreglo contenedor de hilos recolectores
        Thread[] tecnicos = new Thread[T]; // Arreglo contenedor de hilos tecnicos

        /* Creación de hilos recolectores */
        for (int i = 0; i < R; i++) {
            recolectores[i] = new Thread(new Recolector("R" + (i + 1), bufferMuestras, M, finRecoleccion),
                    "Recolector " + (i + 1));
        }

        /* Creacion de hilos tecnicos */
        for (int i = 0; i < T; i++) {
            tecnicos[i] = new Thread(new Tecnico("T" + (i + 1), bufferMuestras, muestrasEtiquetadas),
                    "Tecnico " + (i + 1));
        }

        /* Inicialización de hilos recolectores */
        for (int i = 0; i < R; i++) {
            recolectores[i].start();
        }

        /* Inicialización de hilos tecnicos */
        for (int i = 0; i < T; i++) {
            tecnicos[i].start();
        }

        finRecoleccion.await(); // Puede ser reemplazado por un join() de todos los recolectores.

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

    public static LinkedBlockingQueue<Muestra> etapaDos(LinkedBlockingQueue<Muestra> muestrasEtiquetadas, int LOTE_SIZE,
            int ESPECIALISTAS_P_ESTACION, int E) throws InterruptedException {
        // Creacion de lotes a partir de las muestras preparadas
        int cantLotes = (int) (muestrasEtiquetadas.size() / LOTE_SIZE);
        int muestrasRestantes = muestrasEtiquetadas.size() % LOTE_SIZE;
        if (muestrasRestantes != 0) { // En caso de que no sea redondo, debe haber un lote mas que sea mas chiquito
                                      // con las muestras restantes
            cantLotes++;
        }
        // Muestra[][] lotes = new Muestra[cantLotes][];
        Lista<Lista<Muestra>> lotes = new Lista<>();
        for (int i = 1; i <= cantLotes - 1; i++) { // Generaacion de lotes
            lotes.insertar(generarLote(muestrasEtiquetadas, LOTE_SIZE), i);
        }
        if (muestrasRestantes == 0) {
            // Si el tamaño de los lotes es justo, se crea un lote mas con normalidad.
            lotes.insertar(generarLote(muestrasEtiquetadas, LOTE_SIZE), cantLotes);
        } else {
            // Si sobran muestras, se crea un lote mas pequeño.
            lotes.insertar(generarLote(muestrasEtiquetadas, muestrasRestantes), cantLotes);
        }

        LinkedBlockingQueue<Muestra> muestrasAnalizadas = new LinkedBlockingQueue<>();
        // Distribucion de los lotes generados
        Lista<Estacion> estaciones = new Lista<>();
        for (int i = 1; i <= E; i++) {
            estaciones.insertar(new Estacion(muestrasAnalizadas), i);
        }
        int i = 1;
        int j = 0;
        while (i <= cantLotes) {
            estaciones.recuperar(j + 1).agregarLote(lotes.recuperar(i));
            i++;
            j = (j + 1) % E;
        }

        int cantEstaciones = estaciones.longitud();
        Thread[][] especialistas = new Thread[cantEstaciones][ESPECIALISTAS_P_ESTACION];
        Thread[] almacenadores = new Thread[cantEstaciones];
        for (i = 0; i < cantEstaciones; i++) {
            Estacion asignada = estaciones.recuperar(i + 1);
            CyclicBarrier barreraSincronizacion = new CyclicBarrier(ESPECIALISTAS_P_ESTACION);
            almacenadores[i] = new Thread(new Almacenador(asignada), "Almacenador " + i);
            especialistas[i][0] = new Thread(new Fisico("F" + (i + 1), barreraSincronizacion, asignada),
                    "Fisico " + (i + 1));
            especialistas[i][1] = new Thread(new Microbiologico("M" + (i + 1), barreraSincronizacion, asignada),
                    "Microbiologico " + (i + 1));
            especialistas[i][2] = new Thread(new Quimico("Q" + (i + 1), barreraSincronizacion, asignada),
                    "Quimico " + (i + 1));
            especialistas[i][3] = new Thread(new Toxicologico("T" + (i + 1), barreraSincronizacion, asignada),
                    "Toxicologico " + (i + 1));
        }

        for (i = 0; i < cantEstaciones; i++) {
            for (j = 0; j < ESPECIALISTAS_P_ESTACION; j++) {
                especialistas[i][j].start();
            }
            almacenadores[i].start();
        }

        for (i = 0; i < cantEstaciones; i++) {
            for (j = 0; j < ESPECIALISTAS_P_ESTACION; j++) {
                especialistas[i][j].join();
            }
            almacenadores[i].join();
        }

        System.out.println("Los especialistas finalizaron su jornada");
        return muestrasAnalizadas;
    }

    public static void etapaTres(LinkedBlockingQueue<Muestra> muestras) throws InterruptedException {
        final int BANDEJA_SIZE = 10; // Tamaño maximo de muestras que puede tener una bandeja
        final int MAX_BANDEJAS = 5; // Cantidad máxima de bandejas que pueden analizar los especialistas en una
                                    // jornada
        Lista<Lista<Muestra>> muestrasE1, muestrasE2;
        muestrasE1 = new Lista<>();
        muestrasE2 = new Lista<>();
        int bandeja = 1;
        while ((bandeja <= MAX_BANDEJAS) && (!muestras.isEmpty())) {
            int cantE1 = Math.min(BANDEJA_SIZE, muestras.size()); // Si quedan mas de 10 muestras, pondra 10 muestras en
                                                                  // esta bandeja, y si quedan menos pondra las que
                                                                  // queden
            muestrasE1.insertar(generarLote(muestras, cantE1), bandeja);
            int cantE2 = Math.min(BANDEJA_SIZE, muestras.size());
            muestrasE2.insertar(generarLote(muestras, cantE2), bandeja);

            bandeja++;
        }

        System.out.println("Muestras que recibe 1");
        System.out.println(muestrasE1.toStringVert());
        System.out.println("Muestras que recibe 2");
        System.out.println(muestrasE2.toStringVert());

        Exchanger<Lista<Muestra>> exchanger = new Exchanger<>();
        Thread encargadoQuimico = new Thread(new EspecialistaEncargado("Q", exchanger, muestrasE1),
                "Encargado Quimico");
        Thread encargadoMicrobiologico = new Thread(new EspecialistaEncargado("M", exchanger, muestrasE2),
                "Encargado Microbiologico");
        
        encargadoQuimico.start();
        encargadoMicrobiologico.start();
        encargadoQuimico.join();
        encargadoMicrobiologico.join();
    }

    public static void cargarJornada() throws InterruptedException {
        Thread.sleep(1000);
        System.out.print(".");
        Thread.sleep(1000);
        System.out.print(".");
        Thread.sleep(1000);
        System.out.print(".");
    }

    public static void main(String[] args) {
        /* ETAPA 1 */
        final int R, M, T, C;
        R = 10; // Cantidad de recolectores
        M = 16; // Muestras recolectadas p/jornadap/recolector
        T = 10; // Cantidada de tecnicos
        C = 50; // Capacidad del almacenamiento refrigerado
        LinkedBlockingQueue<Muestra> muestrasListas = new LinkedBlockingQueue<>(); // Cola/buffer donde los tecnicos
                                                                                   // dejan las muestras listas para
                                                                                   // analisis
                                                                                   // y los especialistas dejan las
                                                                                   // muestras ya analizadas
        final int LOTE_SIZE = 4; // Tamaño de los lotes que reciben los especialistas
        final int E = 1; // Cantidad de estaciones de analisis
        final int ESPECIALISTAS_P_ESTACION = 4; // Cantidad de especialistas por estacion.

        int n = 5;
        for (int jornada = 1; jornada <= n; jornada++) {
            muestrasListas.clear();
            try {
                etapaUno(R, M, T, C, muestrasListas);
                System.out.println("Finalizo la etapa 1 (Recepción y Preparación)");
                LinkedBlockingQueue<Muestra> muestrasAnalizadas = etapaDos(muestrasListas, LOTE_SIZE,
                        ESPECIALISTAS_P_ESTACION, E);
                System.out.println("Finalizo la etapa 2 (Análisis Integral)");
                System.out.println("Muestras listas para etapa 3: \n" + muestrasAnalizadas);
                etapaTres(muestrasAnalizadas);
                System.out.println("Finalizo la etapa 3 (Control Complementario)");
                System.out.println("Se esta cargando la jornada " + (jornada + 1));
                cargarJornada();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        /**
         * PROXIMAS COSAS A HACER
         * 
         * HACER QUE EL ALMACENADOR SE DETENGA SOLO SI SU ESTACION NO TIENE LOTES.
         * ETAPA 3
         */
    }
}
