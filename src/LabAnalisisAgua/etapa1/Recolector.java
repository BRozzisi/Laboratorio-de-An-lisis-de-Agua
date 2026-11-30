package LabAnalisisAgua.etapa1;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import LabAnalisisAgua.auxiliares.RandomNumber;

public class Recolector implements Runnable {
    private String id;
    private int M;
    private ArrayBlockingQueue<Muestra> almacenRefrigerado;
    private CountDownLatch finRecoleccion;

    public Recolector(String id, ArrayBlockingQueue<Muestra> buffer, int cant, CountDownLatch fin) {
        this.id = id;
        this.almacenRefrigerado = buffer;
        this.M = cant;
        this.finRecoleccion = fin;
    }

    public void run() {
        try {
            for (int i = 0; i < M; i++) {
                Thread.sleep(RandomNumber.random(2500, 5000)); // Tiempo que tarda en recolectar
                Muestra nuevaMuestra = new Muestra(id + "-" + i, RandomNumber.random(25, 50));
                almacenRefrigerado.add(nuevaMuestra);
            }
            finRecoleccion.countDown();
        } catch (InterruptedException e) {}
    }
}
