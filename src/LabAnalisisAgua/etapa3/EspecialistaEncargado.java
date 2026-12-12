package LabAnalisisAgua.etapa3;

import LabAnalisisAgua.auxiliares.Lista;
import LabAnalisisAgua.auxiliares.RandomNumber;
import java.util.concurrent.Exchanger;
import java.util.concurrent.LinkedBlockingQueue;
import LabAnalisisAgua.etapa1.Muestra;

public class EspecialistaEncargado implements Runnable {
    private static final Muestra MUESTRA_FINAL = new Muestra("FIN", -1);
    private static final int MAX_BANDEJAS = 5;
    private static final int MUESTRAS_BANDEJA = 10;
    private final String id;
    private final Exchanger<Lista<Muestra>> exchanger;
    private final LinkedBlockingQueue<Lista<Muestra>> bandejas;

    public EspecialistaEncargado(String nombre, Exchanger<Lista<Muestra>> exchanger, LinkedBlockingQueue<Lista<Muestra>> bandejas) {
        this.id = nombre;
        this.exchanger = exchanger;
        this.bandejas = bandejas;
    }

    public void reiniciar() {
        bandejas.clear();
    }

    @Override
    public void run() {
        try {
            int lote = 1;
            boolean quedanLotes = true;
            while ((lote <= MAX_BANDEJAS) && (quedanLotes)) {
                Lista<Muestra> bandeja = bandejas.take();
                if ((!bandeja.esVacia()) && (bandeja.recuperar(1).equals(MUESTRA_FINAL))) {
                    quedanLotes = false;
                } else {
                    analizarBandeja(bandeja, lote + "");
                    System.out.println(id + " terminó de analizar su bandeja " + lote);
                    bandeja = exchanger.exchange(bandeja);
                    analizarBandeja(bandeja, lote + "-bis");
                    System.out.println(id + " terminó de analizar la otra bandeja " + lote + "-bis");
                    bandeja = exchanger.exchange(bandeja);
                    Thread.sleep(RandomNumber.random(500, 5000)); // Registra resultados definitivos
                    System.out.println(id + " registró resultados definitivos del lote  " + lote);
                }
                lote++;
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void analizarBandeja(Lista<Muestra> bandeja, String lote) throws InterruptedException {
        for (int muestra = 1; muestra <= bandeja.longitud(); muestra++) {
            System.out.println(id + " analiza la muestra " + muestra + " del lote " + lote);
            Thread.sleep(RandomNumber.random(250, 500));
        }
    }
}
