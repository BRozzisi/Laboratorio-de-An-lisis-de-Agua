package LabAnalisisAgua;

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

    public static void ejecutarJornada(int R, int M, int T, int C,
            int LOTE_SIZE, int E, int ESPECIALISTAS_P_ESTACION)
            throws InterruptedException {

        final Muestra MUESTRA_POISON = new Muestra("FIN", -1); // Muestra utilizada como bandera en todo el programa

        /* Buffer con capacidad limitada donde los Recolectores dejan las muestras */
        ArrayBlockingQueue<Muestra> bufferMuestras = new ArrayBlockingQueue<>(C);
        /* Buffer donde los técnicos dejan las muestras listas para analisis */
        LinkedBlockingQueue<Muestra> muestrasEtiquetadas = new LinkedBlockingQueue<>();
        /*
         * Buffer donde los almacenadores dejan las muestras analizadas por los
         * especialistas
         */
        LinkedBlockingQueue<Muestra> muestrasAnalizadas = new LinkedBlockingQueue<>();
        /* Bandejas con lotes para controles complementarios */
        LinkedBlockingQueue<Lista<Muestra>> bandejasQuimico = new LinkedBlockingQueue<>();
        LinkedBlockingQueue<Lista<Muestra>> bandejasMicro = new LinkedBlockingQueue<>();

        CountDownLatch finRecoleccion = new CountDownLatch(R);

        /* ETAPA 1 */
        /* CREACION RECOLECTORES */
        Thread[] recolectores = new Thread[R];
        for (int i = 0; i < R; i++) {
            recolectores[i] = new Thread(
                    new Recolector("R" + (i + 1), bufferMuestras, M, finRecoleccion),
                    "Recolector " + (i + 1));
        }

        /* CREACION TECNICOS */
        Thread[] tecnicos = new Thread[T];
        for (int i = 0; i < T; i++) {
            tecnicos[i] = new Thread(
                    new Tecnico("T" + (i + 1), bufferMuestras, muestrasEtiquetadas),
                    "Tecnico " + (i + 1));
        }

        /* ETAPA 2 */
        /* CREACION DE ESTACIONES CON SUS ESPECIALISTAS Y ALMACENADOR */
        Estacion[] estaciones = new Estacion[E];
        Thread[][] especialistas = new Thread[E][ESPECIALISTAS_P_ESTACION];
        Thread[] almacenadores = new Thread[E];

        for (int i = 0; i < E; i++) {
            estaciones[i] = new Estacion(muestrasAnalizadas);
            CyclicBarrier barreraSincronizacion = new CyclicBarrier(ESPECIALISTAS_P_ESTACION);

            almacenadores[i] = new Thread(
                    new Almacenador(estaciones[i]),
                    "Almacenador " + (i + 1));
            especialistas[i][0] = new Thread(
                    new Fisico("F" + (i + 1), barreraSincronizacion, estaciones[i]),
                    "Fisico " + (i + 1));
            especialistas[i][1] = new Thread(
                    new Microbiologico("M" + (i + 1), barreraSincronizacion, estaciones[i]),
                    "Microbiologico " + (i + 1));
            especialistas[i][2] = new Thread(
                    new Quimico("Q" + (i + 1), barreraSincronizacion, estaciones[i]),
                    "Quimico " + (i + 1));
            especialistas[i][3] = new Thread(
                    new Toxicologico("T" + (i + 1), barreraSincronizacion, estaciones[i]),
                    "Toxicologico " + (i + 1));
        }

        /* CREACION DE HILOS ARMADORES */
        Thread armadorLotes = new Thread(
                new ArmadorLotes(muestrasEtiquetadas, estaciones, T, LOTE_SIZE),
                "Armador-Lotes");

        Thread armadorBandejas = new Thread(
                new ArmadorBandejas(muestrasAnalizadas, bandejasQuimico, bandejasMicro, E),
                "Armador-Bandejas");

        /* CREACION DE ENCARGADOS CON SU INTERCAMBIADOR */
        Exchanger<Lista<Muestra>> exchanger = new Exchanger<>();
        Thread encargadoQuimico = new Thread(
                new EspecialistaEncargado("Q", exchanger, bandejasQuimico),
                "Encargado-Quimico");
        Thread encargadoMicro = new Thread(
                new EspecialistaEncargado("M", exchanger, bandejasMicro),
                "Encargado-Microbiologico");

        /* INICIALIZACION DE LOS HILOS */
        for (int i = 0; i < R; i++) {
            recolectores[i].start();
        }
        for (int i = 0; i < T; i++) {
            tecnicos[i].start();
        }
        armadorLotes.start();

        for (int i = 0; i < E; i++) {
            for (int j = 0; j < ESPECIALISTAS_P_ESTACION; j++) {
                especialistas[i][j].start();
            }
            almacenadores[i].start();
        }

        armadorBandejas.start();
        encargadoQuimico.start();
        encargadoMicro.start();

        // 6. Coordinación de cierre: esperar recolectores e inyectar poison pills a
        // técnicos
        finRecoleccion.await();
        System.out.println("Los recolectores finalizaron su jornada");

        for (int i = 0; i < T; i++) {
            bufferMuestras.put(MUESTRA_POISON);
        }

        // 7. Esperar finalización limpia de todos los hilos de la jornada
        for (int i = 0; i < R; i++) {
            recolectores[i].join();
        }
        for (int i = 0; i < T; i++) {
            tecnicos[i].join();
        }
        System.out.println("Los técnicos finalizaron su jornada");

        armadorLotes.join();

        for (int i = 0; i < E; i++) {
            for (int j = 0; j < ESPECIALISTAS_P_ESTACION; j++) {
                especialistas[i][j].join();
            }
            almacenadores[i].join();
        }
        System.out.println("Los especialistas de estación finalizaron su jornada");

        armadorBandejas.join();
        encargadoQuimico.join();
        encargadoMicro.join();
        System.out.println("Los encargados de control complementario finalizaron su jornada");
    }

    public static void cargarJornada() throws InterruptedException {
        Thread.sleep(1000);
        System.out.print(".");
        Thread.sleep(1000);
        System.out.print(".");
        Thread.sleep(1000);
        System.out.println(".");
    }

    public static void main(String[] args) {
        final int R = 10; // Cantidad de recolectores
        final int M = 16; // Muestras recolectadas por jornada por recolector
        final int T = 10; // Cantidad de técnicos
        final int C = 8; // Capacidad del almacenamiento refrigerado

        final int LOTE_SIZE = 4; // Tamaño de los lotes que reciben los especialistas
        final int E = 4; // Cantidad de estaciones de análisis
        final int ESPECIALISTAS_P_ESTACION = 4; // Cantidad de especialistas por estación

        int n = 5; // Cantidad de jornadas a simular
        for (int jornada = 1; jornada <= n; jornada++) {
            try {
                System.out.print("Cargando jornada " + (jornada));
                cargarJornada();
                System.out.println("=== INICIO JORNADA " + jornada + " ===");
                ejecutarJornada(R, M, T, C, LOTE_SIZE, E, ESPECIALISTAS_P_ESTACION);
                System.out.println("=== FIN JORNADA " + jornada + " ===");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
