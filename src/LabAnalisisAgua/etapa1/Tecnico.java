package LabAnalisisAgua.etapa1;

import java.util.concurrent.ArrayBlockingQueue;
import LabAnalisisAgua.auxiliares.RandomNumber;

public class Tecnico implements Runnable {
    private static final Muestra MUESTRA_FINAL = new Muestra("FIN", -1);
    private String id;
    private ArrayBlockingQueue<Muestra> almacenRefrigerado; // Recurso compartido con los Recolectores
    private ArrayBlockingQueue<Muestra> muestrasEtiquetadas; // Recurso compartido entre Tecnicos (Después se entrega a los especialistas)

    public Tecnico(String id, ArrayBlockingQueue<Muestra> buffer, ArrayBlockingQueue<Muestra> almacenamiento) {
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
                    Thread.sleep(RandomNumber.random(2500, 5000)); // Simulacion del tiempo que tarda en etiquetar y
                    muestrasEtiquetadas.add(m);                    // preparar
                }                                                  
            } while (!m.equals(MUESTRA_FINAL));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
