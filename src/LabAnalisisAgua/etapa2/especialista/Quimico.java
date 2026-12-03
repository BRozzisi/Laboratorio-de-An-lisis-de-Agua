package LabAnalisisAgua.etapa2.especialista;

import LabAnalisisAgua.auxiliares.RandomNumber;
import LabAnalisisAgua.etapa2.Estacion;
import java.util.concurrent.CyclicBarrier;

public class Quimico extends Especialista {

    public Quimico(String id, CyclicBarrier cb, Estacion e) {
        super(id, cb, e);
    }

    @Override
    public void sePrepara() throws InterruptedException {
        Thread.sleep(RandomNumber.random(1000, 2000));
    }

    public void analiza() throws InterruptedException {
        Thread.sleep(RandomNumber.random(1000, 2000));
    }

    public void validacion() throws InterruptedException {
        Thread.sleep(RandomNumber.random(1000, 2000));
    }
}
