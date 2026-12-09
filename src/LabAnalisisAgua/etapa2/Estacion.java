package LabAnalisisAgua.etapa2;

import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.LinkedBlockingQueue;
import LabAnalisisAgua.auxiliares.Lista;
import LabAnalisisAgua.etapa1.Muestra;
/**
 * Suponemos que por protocolo, los especialistas deben analizar las muestras en el orden que estan en el lote.
 * Es decir que deberan esperar a que el que esta usando la primera muestra termine para empezar y asi sucesivamente.
 * Estacion
 */
public class Estacion {
    private final ReentrantLock mutex = new ReentrantLock();
    private final ReentrantLock muestrasListas = new ReentrantLock();
    private final Condition esperaMuestrasListas = muestrasListas.newCondition();
    private static final int CANT_ESPECIALISTAS = 4;

    private Lista<Lista<Muestra>> lotes;
    private int loteActual;
    private Lista<Lista<Condition>> muestrasCtoEspera;
    private int cantEspecialistasFinalizaron;
    private LinkedBlockingQueue<Muestra> muestrasAnalizadas;

    public Estacion(LinkedBlockingQueue<Muestra> ma) {
        this.loteActual = -1;
        this.lotes = new Lista<>();
        this.muestrasCtoEspera = new Lista<>();
        this.cantEspecialistasFinalizaron = 0;
        this.muestrasAnalizadas = ma;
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
            muestrasListas.lock();
            cantEspecialistasFinalizaron++;
            if ((cantEspecialistasFinalizaron % CANT_ESPECIALISTAS) == 0) {
                loteActual++;
                esperaMuestrasListas.signal();
                if (loteActual > lotes.longitud()) {
                    loteActual = -1;
                }
            }
            muestrasListas.unlock();
        }
        return esUltimo;
    }

    public boolean ponerMuestrasBandeja(int i) throws InterruptedException {
        muestrasListas.lock();
        while ((cantEspecialistasFinalizaron <= 0) || ((cantEspecialistasFinalizaron % CANT_ESPECIALISTAS) != 0)) {
            esperaMuestrasListas.await();
        }
        cantEspecialistasFinalizaron -= CANT_ESPECIALISTAS;
        muestrasListas.unlock();
        // mutex.lock();
        // Solo es necesario el lock si la cantidad de lotes se pudiese modificar a lo largo de la ejecución
        boolean quedanLotes = (i < lotes.longitud());
        /* El lote en i solo puede ser accedido por el hilo Almacenador ya que los Especialistas finalizaron con este
        lote en su totalidad, por lo tanto no necesita el lock */
        Lista<Muestra> loteAnalizado = lotes.recuperar(i);
        // mutex.unlock();
        while (!loteAnalizado.esVacia()) {
            muestrasAnalizadas.put(loteAnalizado.recuperar(1));
            loteAnalizado.eliminar(1);
        }
        return quedanLotes;
    }

    public boolean quedaJornada() {
        mutex.lock();
        boolean quedaJornada = (loteActual != -1);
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
}
