package LabAnalisisAgua.etapa2.especialista;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import LabAnalisisAgua.etapa2.Estacion;
import LabAnalisisAgua.etapa1.Muestra;
import LabAnalisisAgua.auxiliares.RandomNumber;

public abstract class Especialista implements Runnable {
    private String id;
    private CyclicBarrier alistamiento;
    private Estacion estacion;
    private int tiempoMin;
    private int tiempoMax;
    
    public Especialista(String id, CyclicBarrier cb, Estacion e, int min, int max) {
        this.id = id;
        this.alistamiento = cb;
        this.estacion = e;
        this.tiempoMin = min;
        this.tiempoMax = max;
    }

    public void run() {
        try {
            Thread.sleep(RandomNumber.random(tiempoMin, tiempoMax)); // Se prepara
            alistamiento.await();
            int j = 1;
            while (estacion.quedaJornada()) {
                boolean terminoLote = false;
                int i = 1;
                System.out.println(id +  " esta listo para iniciar a analizar el lote " + j); 
                while (!terminoLote) {
                    Muestra paraAnalisis = estacion.tomarMuestra(i);
                    System.out.println(id + " analiza la muestra " + i + " del lote");
                    Thread.sleep(RandomNumber.random(tiempoMin, tiempoMax)); // Analiza
                    terminoLote = estacion.dejarMuestra(i, paraAnalisis);
                    i++;
                }
                System.out.println(id + " esta listo para iniciar a validar el lote " + j);
                alistamiento.await();
                Thread.sleep(RandomNumber.random(tiempoMin, tiempoMax)); // Valida
                estacion.finalizarValidacion();
                alistamiento.await();
                j++;
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (BrokenBarrierException bbe) {
            bbe.printStackTrace();
        }
    }
}
