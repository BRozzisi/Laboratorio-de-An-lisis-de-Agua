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
            while (estacion.quedaJornada()) {
                boolean terminoLote = false;
                int i = 1;
                // En la primera vuelta, este await sirve para que los especialistas esperen a que todos los otros
                // especialistas esten preparados. En las vueltas siguientes, sirve para que los especialistas esperen
                // a que los otros terminen la validacion del lote anterior.
                System.out.println(id +  " esta listo para iniciar a analizar el lote");
                alistamiento.await(); 
                while (!terminoLote) {
                    Muestra paraAnalisis = estacion.tomarMuestra(i);
                    System.out.println(id + " analiza la muestra " + i + " del lote");
                    analiza();
                    terminoLote = estacion.dejarMuestra(i, paraAnalisis);
                    i++;
                }
                System.out.println(id + " esta listo para iniciar a validar el lote");
                alistamiento.await();
                validacion();
            }
        } catch (NullPointerException npe) {
            npe.printStackTrace();
            System.out.println(id + " NULL POINTER EXCEPTION");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public abstract void sePrepara() throws InterruptedException;

    public abstract void analiza() throws InterruptedException;

    public abstract void validacion() throws InterruptedException;
}
