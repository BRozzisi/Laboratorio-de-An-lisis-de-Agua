package LabAnalisisAgua.etapa1;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import LabAnalisisAgua.auxiliares.RandomNumber;

public class Tecnico implements Runnable {
    private static final Muestra MUESTRA_FINAL = new Muestra("FIN", -1);
    private String id;
    private ArrayBlockingQueue<Muestra> almacenRefrigerado; // Recurso compartido con los Recolectores
    private LinkedBlockingQueue<Muestra> muestrasEtiquetadas; // Recurso compartido entre Tecnicos (Después se entrega a los especialistas)

    public Tecnico(String id, ArrayBlockingQueue<Muestra> buffer, LinkedBlockingQueue<Muestra> almacenamiento) {
        this.id = id;
        this.almacenRefrigerado = buffer;
        this.muestrasEtiquetadas = almacenamiento;
    }

    public void run() {
        try {
            Muestra m = null;
            do {
                m = almacenRefrigerado.take();
                if (!m.equals(MUESTRA_FINAL)) {
                    System.out.println(id + " tomó la muestra " + m.getId() + " del almacén");
                    m.setMl(RandomNumber.random(25, 50));
                    Thread.sleep(RandomNumber.random(500, 1000)); // Simulacion del tiempo que tarda en etiquetar y
                    muestrasEtiquetadas.put(m);                    // preparar
                }                                                  
            } while (!m.equals(MUESTRA_FINAL));
            muestrasEtiquetadas.put(MUESTRA_FINAL);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
