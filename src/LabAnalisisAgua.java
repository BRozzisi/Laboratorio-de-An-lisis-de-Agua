import LabAnalisisAgua.etapa1.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ArrayBlockingQueue;

public class LabAnalisisAgua {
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
            bufferMuestras.add(MUESTRA_POISON);
        }

        for (int i = 0; i < T; i++) {
            tecnicos[i].join();
        }

        System.out.println("Los técnicos finalizaron su jornada");
    }
    public static void main(String[] args) throws Exception {
        /* ETAPA 1 */
        int R, M, T, C; // Cant. de Recolectores, Muestras p/recolector, Tecnicos y Capacidad del almacenamiento refrigerado
        R = 4; M = 4; T = 4; C = 25;
        ArrayBlockingQueue<Muestra> muestrasEtiquetadas = new ArrayBlockingQueue<>(R*M); // Cola/buffer donde los tecnicos dejan las muestras listas

        try {
            etapaUno(R, M, T, C, muestrasEtiquetadas);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
