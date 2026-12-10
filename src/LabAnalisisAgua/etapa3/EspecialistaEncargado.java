package LabAnalisisAgua.etapa3;

import LabAnalisisAgua.auxiliares.Lista;
import LabAnalisisAgua.auxiliares.RandomNumber;
import java.util.concurrent.Exchanger;
import LabAnalisisAgua.etapa1.Muestra;

public class EspecialistaEncargado implements Runnable {
    private final String id;
    private final Exchanger<Lista<Muestra>> exchanger;
    private final Lista<Lista<Muestra>> bandejas;

    public EspecialistaEncargado(String nombre, Exchanger<Lista<Muestra>> exchanger, Lista<Lista<Muestra>> bandejas) {
        this.id = nombre;
        this.exchanger = exchanger;
        this.bandejas = bandejas;
    }

    @Override
    public void run() {
        try {
            int cantBandejas = bandejas.longitud();
            for (int lote = 1; lote <= cantBandejas; lote++) {
                Lista<Muestra> bandeja = bandejas.recuperar(lote);
                analizarBandeja(bandeja, lote);
                System.out.println(id + " terminó de analizar su bandeja " + lote);
                bandeja = exchanger.exchange(bandeja);
                analizarBandeja(bandeja, lote);
                System.out.println(id + " terminó de analizar la otra bandeja " + lote);
                bandeja = exchanger.exchange(bandeja);
                System.out.println(id + " registró resultados definitivos del lote " + lote);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void analizarBandeja(Lista<Muestra> bandeja, int lote) throws InterruptedException {
        int cantMuestras = bandeja.longitud();
        for (int muestra = 1; muestra < cantMuestras; muestra++) {
            System.out.println(id + " analiza la muestra " + muestra + " del lote " + lote);
            Thread.sleep(RandomNumber.random(500, 1500));
        }
    }
}
