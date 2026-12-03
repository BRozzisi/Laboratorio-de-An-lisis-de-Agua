package LabAnalisisAgua.etapa2;

import java.util.concurrent.locks.ReentrantLock;
import java.util.Arrays;
import java.util.concurrent.locks.Condition;
import LabAnalisisAgua.etapa1.Muestra;

/**
 * Suponemos que por protocolo, los especialistas deben analizar las muestras en el orden que estan en el lote.
 * Es decir que deberan esperar a que el que esta usando la primera muestra termine para empezar y asi sucesivamente.
 * Estacion
 */
public class Estacion {
    private String id;
    private static final ReentrantLock mutex = new ReentrantLock();
    private Muestra[][] lotes;
    private int loteActual;
    private Condition[][] muestrasCtoEspera;

    public Estacion(String id) {
        this.id = id;
        this.loteActual = -1;
    }

    public Muestra tomarMuestra(int i) throws InterruptedException {
        mutex.lock();
        while (lotes[loteActual][i] == null) {
            muestrasCtoEspera[loteActual][i].await();
        }
        Muestra m = lotes[loteActual][i];
        lotes[loteActual][i] = null;
        mutex.unlock();
        return m;
    }

    public boolean dejarMuestra(int i, Muestra m) {
        mutex.lock();
        lotes[loteActual][i] = m;
        muestrasCtoEspera[loteActual][i].signal();
        mutex.unlock();
        boolean esUltimo = false;
        if (i == lotes[loteActual].length-1) {
            esUltimo = true;
        }
        return esUltimo;
    }

    public void agregarLote(Muestra[] lote) {
        mutex.lock();
        if (lotes == null) {
            lotes = new Muestra[1][];
            loteActual = 0;
            muestrasCtoEspera = new Condition[1][];
        } else {
            Muestra[][] nuevoCtoLotes = Arrays.copyOf(lotes, lotes.length + 1);
            nuevoCtoLotes[nuevoCtoLotes.length - 1] = lote;
            this.lotes = nuevoCtoLotes;

            Condition[][] nuevoCtosEspera = Arrays.copyOf(muestrasCtoEspera, muestrasCtoEspera.length + 1);
            nuevoCtosEspera[nuevoCtosEspera.length - 1] = new Condition[lote.length];
            this.muestrasCtoEspera = nuevoCtosEspera;
        }
        for (int i = 0; i < lote.length; i++) { 
            
        }
        mutex.unlock();
    }

    /* METODO DE DEBUGGING */
    public Muestra[][] getLotes() {
        return this.lotes;
    }

    /** Hacer que el especialista quimico avise que se cambia de lote cuando todos terminan */
}
