package LabAnalisisAgua.etapa2.especialista;

import java.util.concurrent.CyclicBarrier;
import LabAnalisisAgua.etapa2.Estacion;
import LabAnalisisAgua.etapa1.Muestra;

public abstract class Especialista implements Runnable {
    protected String id;
    protected CyclicBarrier alistamiento;
    protected Estacion estacion;
    
    public Especialista(String id, CyclicBarrier cb, Estacion e) {
        this.id = id;
        this.alistamiento = cb;
        this.estacion = e;
    }

    public void run() {
        try {
            sePrepara();
            boolean termino = false; int i = 0;
            alistamiento.await();
            while (!termino) {
                Muestra paraAnalisis = estacion.tomarMuestra(i);
                analiza();
                termino = estacion.dejarMuestra(i, paraAnalisis);
                i++;
            }
            alistamiento.await();
            validacion();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public abstract void sePrepara() throws InterruptedException;

    public abstract void analiza() throws InterruptedException;

    public abstract void validacion() throws InterruptedException;
}
