package LabAnalisisAgua.etapa3;

import java.util.concurrent.LinkedBlockingQueue;
import LabAnalisisAgua.auxiliares.Lista;
import LabAnalisisAgua.etapa1.Muestra;

public class ArmadorBandejas implements Runnable {
    private static final Muestra MUESTRA_FINAL = new Muestra("FIN", -1);
    private static final int BANDEJA_SIZE = 10;
    private static final int MAX_BANDEJAS = 5;

    private final LinkedBlockingQueue<Muestra> muestrasAnalizadas;
    private final LinkedBlockingQueue<Lista<Muestra>> bandejasQ;
    private final LinkedBlockingQueue<Lista<Muestra>> bandejasM;
    private final int cantEstaciones;

    public ArmadorBandejas(LinkedBlockingQueue<Muestra> muestrasAnalizadas,
            LinkedBlockingQueue<Lista<Muestra>> bandejasQ,
            LinkedBlockingQueue<Lista<Muestra>> bandejasM,
            int cantEstaciones) {
        this.muestrasAnalizadas = muestrasAnalizadas;
        this.bandejasQ = bandejasQ;
        this.bandejasM = bandejasM;
        this.cantEstaciones = cantEstaciones;
    }

    @Override
    public void run() {
        try {
            int estacionesFinalizadas = 0;
            int lote = 1;
            Lista<Muestra> bandeja1 = new Lista<>();
            Lista<Muestra> bandeja2 = new Lista<>();

            while ((estacionesFinalizadas < cantEstaciones) && (lote <= MAX_BANDEJAS)) {
                Muestra m = muestrasAnalizadas.take();
                if (m.equals(MUESTRA_FINAL)) {
                    estacionesFinalizadas++;
                } else {
                    if (bandeja1.longitud() < BANDEJA_SIZE) {
                        bandeja1.insertar(m, bandeja1.longitud() + 1);
                    } else {
                        bandeja2.insertar(m, bandeja2.longitud() + 1);
                    }

                    if (bandeja1.longitud() == BANDEJA_SIZE && bandeja2.longitud() == BANDEJA_SIZE) {
                        bandejasQ.put(bandeja1);
                        bandejasM.put(bandeja2);
                        bandeja1 = new Lista<>();
                        bandeja2 = new Lista<>();
                        lote++;
                    }
                }
            }

            if ((lote <= MAX_BANDEJAS) && (!bandeja1.esVacia())) {
                bandejasQ.put(bandeja1);
                bandejasM.put(bandeja2);
            }

            if (bandejasQ.size() < MAX_BANDEJAS) {
                Lista<Muestra> finControl = new Lista<>();
                finControl.insertar(MUESTRA_FINAL, 1);
                bandejasQ.put(finControl);
                bandejasM.put(finControl.clone());
            }
        } catch (InterruptedException e) {
            
        }
    }
}
