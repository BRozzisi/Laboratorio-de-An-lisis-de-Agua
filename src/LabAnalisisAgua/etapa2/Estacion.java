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
    private final Condition esperaNuevoLote = mutex.newCondition();
    private final ReentrantLock muestrasListas = new ReentrantLock();
    private final Condition esperaMuestrasListas = muestrasListas.newCondition();
    private static final int CANT_ESPECIALISTAS = 4;
    private static final Muestra MUESTRA_FINAL = new Muestra("FIN", -1);

    private Lista<Lista<Muestra>> lotes;
    private int loteActual;
    private Lista<Condition> muestrasCtoEspera;
    private int cantEspecialistasFinalizaron;
    private LinkedBlockingQueue<Muestra> muestrasAnalizadas;
    private boolean noMasLotes;

    public Estacion(LinkedBlockingQueue<Muestra> ma) {
        this.loteActual = 1;
        this.lotes = new Lista<>();
        this.muestrasCtoEspera = new Lista<>();
        this.cantEspecialistasFinalizaron = 0;
        this.muestrasAnalizadas = ma;
        this.noMasLotes = false;
    }

    public void reiniciar() {
        loteActual = 1;
        lotes.vaciar();
        cantEspecialistasFinalizaron = 0;
        muestrasAnalizadas.clear();
        noMasLotes = false;
    }

    public Muestra tomarMuestra(int i) throws InterruptedException {
        mutex.lock();
        while (lotes.recuperar(loteActual).recuperar(i) == null) {
            muestrasCtoEspera.recuperar(i).await();
        }
        Muestra m = lotes.recuperar(loteActual).recuperar(i);
        lotes.recuperar(loteActual).cambiar(i, null);
        mutex.unlock();
        return m;
    }

    public boolean dejarMuestra(int i, Muestra m) {
        mutex.lock();
        lotes.recuperar(loteActual).cambiar(i, m);
        muestrasCtoEspera.recuperar(i).signal();
        boolean esUltimo = (i == lotes.recuperar(loteActual).longitud());
        mutex.unlock();
        return esUltimo;
    }

    public void finalizarValidacion() {
        muestrasListas.lock();
        cantEspecialistasFinalizaron++;
        if ((cantEspecialistasFinalizaron % CANT_ESPECIALISTAS) == 0) {
            loteActual++;
            esperaMuestrasListas.signal();
        }
        muestrasListas.unlock();
    }

    public boolean ponerMuestrasBandeja(int i) throws InterruptedException {
        muestrasListas.lock();
        mutex.lock();
        boolean guardarLote = (i <= lotes.longitud());
        mutex.unlock();
        while (((cantEspecialistasFinalizaron <= 0) || ((cantEspecialistasFinalizaron % CANT_ESPECIALISTAS) != 0)) && !(noMasLotes && !guardarLote)) {
            // Se debe mantener esperando si
            // No termino ningun especialista o hay una cantidad no multiplo de CANT_ESPECIALISTAS que terminaron Y
            // van a llegar mas lotes O queda alguno existente pendiente de guardar.
            esperaMuestrasListas.await();
            mutex.lock();
            guardarLote = (i <= lotes.longitud());
            mutex.unlock();
        }
        if (cantEspecialistasFinalizaron >= CANT_ESPECIALISTAS) {
            cantEspecialistasFinalizaron -= CANT_ESPECIALISTAS;
        }
        muestrasListas.unlock();
        mutex.lock();
        // El almacenador continua si existe un lote i + 1 o si van a llegar mas lotes
        boolean continuar = ((i < lotes.longitud()) || (!noMasLotes));
        mutex.unlock();
        if (guardarLote) {
            Lista<Muestra> loteAnalizado = lotes.recuperar(i);
            while (!loteAnalizado.esVacia()) {
                Muestra m = loteAnalizado.recuperar(1);
                if (m != null) {
                    muestrasAnalizadas.put(m);
                } else {
                    System.err.println("ERROR: SE INGRESO UNA MUESTRA NULL");
                }
                loteAnalizado.eliminar(1);
            }
        }
        return continuar;
    }

    public boolean quedaJornada() throws InterruptedException {
        mutex.lock();
        while ((loteActual > lotes.longitud()) && (!noMasLotes)) {
            esperaNuevoLote.await();
        }
        boolean quedaJornada = (loteActual <= lotes.longitud());
        mutex.unlock();
        return quedaJornada;
    }

    public void agregarLote(Lista<Muestra> lote) {
        mutex.lock();
        if (lotes.esVacia()) {
            int loteSize = lote.longitud();
            for (int i = 1; i <= loteSize; i++) {
                muestrasCtoEspera.insertar(mutex.newCondition(), i);
            }
        }
        lotes.insertar(lote, lotes.longitud() + 1);
        esperaNuevoLote.signalAll();
        mutex.unlock();
    }

    public void terminarJornada() {
        mutex.lock();
        noMasLotes = true;
        esperaNuevoLote.signalAll();
        mutex.unlock();

        muestrasListas.lock();
        esperaMuestrasListas.signal();
        muestrasListas.unlock();
    }

    public void cerrarEstacion() throws InterruptedException {
        muestrasListas.lock();
        muestrasAnalizadas.put(MUESTRA_FINAL);
        muestrasListas.unlock();
    }
}
