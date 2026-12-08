package LabAnalisisAgua.etapa2.especialista;

import LabAnalisisAgua.auxiliares.RandomNumber;
import LabAnalisisAgua.etapa2.Estacion;
import java.util.concurrent.CyclicBarrier;

public class Microbiologico extends Especialista {

    public Microbiologico(String id, CyclicBarrier cb, Estacion e) {
        super(id, cb, e);
    }

    @Override
    public void sePrepara() throws InterruptedException {
        Thread.sleep(RandomNumber.random(2000, 4000));
    }

    public void analiza() throws InterruptedException {
        Thread.sleep(RandomNumber.random(2000, 4000));
    }

    public void validacion() throws InterruptedException {
        Thread.sleep(RandomNumber.random(2000, 4000));
    }
}
