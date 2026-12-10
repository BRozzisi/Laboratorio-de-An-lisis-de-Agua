package LabAnalisisAgua.etapa2.especialista;

import LabAnalisisAgua.auxiliares.RandomNumber;
import LabAnalisisAgua.etapa2.Estacion;
import java.util.concurrent.CyclicBarrier;

public class Toxicologico extends Especialista {

    public Toxicologico(String id, CyclicBarrier cb, Estacion e) {
        super(id, cb, e, 400, 800);
    }
}
