package LabAnalisisAgua.etapa2;

import java.util.concurrent.locks.ReentrantLock;
import java.util.Arrays;
import java.util.concurrent.locks.Condition;
import LabAnalisisAgua.etapa1.Muestra;
import LabAnalisisAgua.auxiliares.Lista;

/**
 * Suponemos que por protocolo, los especialistas deben analizar las muestras en el orden que estan en el lote.
 * Es decir que deberan esperar a que el que esta usando la primera muestra termine para empezar y asi sucesivamente.
 * Estacion
 */
public class Estacion {
    private static final ReentrantLock mutex = new ReentrantLock();
    private static final int CANT_ESPECIALISTAS = 4;

    private String id;
    private Lista<Lista<Muestra>> lotes;
    private int loteActual;
    private Lista<Lista<Condition>> muestrasCtoEspera;
    private int cantEspecialistasFinalizaron;

    public Estacion(String id) {
        this.id = id;
        this.loteActual = -1;
        this.lotes = new Lista<>();
        this.muestrasCtoEspera = new Lista<>();
        this.cantEspecialistasFinalizaron = 0;
    }

    public Muestra tomarMuestra(int i) throws InterruptedException {
        mutex.lock();
        while (lotes.recuperar(loteActual).recuperar(i) == null) {
            muestrasCtoEspera.recuperar(loteActual).recuperar(i).await();
        }
        Muestra m = lotes.recuperar(loteActual).recuperar(i);
        lotes.recuperar(loteActual).cambiar(i, null);
        mutex.unlock();
        return m;
    }

    public boolean dejarMuestra(int i, Muestra m) {
        mutex.lock();
        lotes.recuperar(loteActual).cambiar(i, m);
        muestrasCtoEspera.recuperar(loteActual).recuperar(i).signal();
        boolean esUltimo = finalizarAnalisis(i);
        mutex.unlock();
        return esUltimo;
    }

    private boolean finalizarAnalisis(int i) {
        boolean esUltimo = false;
        if (i == lotes.recuperar(loteActual).longitud()) {
            esUltimo = true;
            cantEspecialistasFinalizaron++;
            // System.out.println("cantEspecialistasFinalizaron = " + cantEspecialistasFinalizaron);
            if (cantEspecialistasFinalizaron == CANT_ESPECIALISTAS) {
                loteActual++;
                cantEspecialistasFinalizaron = 0;
                // System.out.println("loteActual = " + loteActual);
                if (loteActual > lotes.longitud()) {
                    loteActual = -1;
                }
            }
        }
        return esUltimo;
    }

    public boolean quedaJornada() {
        mutex.lock();
        boolean quedaJornada = (loteActual == -1);
        mutex.unlock();
        return quedaJornada;
    }

    public void agregarLote(Lista<Muestra> lote) {
        mutex.lock();
        if (loteActual == -1) {
            loteActual = 1;
        }
        lotes.insertar(lote, lotes.longitud() + 1);
        Lista<Condition> nuevoLoteCtoEspera = new Lista<>();
        int loteSize = lote.longitud();
        for (int i = 1; i <= loteSize; i++) {
            nuevoLoteCtoEspera.insertar(mutex.newCondition(), i);
        }
        muestrasCtoEspera.insertar(nuevoLoteCtoEspera, muestrasCtoEspera.longitud() + 1);
        mutex.unlock();
    }

    public Lista<Lista<Muestra>> getLotes() {
        return this.lotes;
    }

    /** Hacer que el especialista quimico avise que se cambia de lote cuando todos terminan */
}
