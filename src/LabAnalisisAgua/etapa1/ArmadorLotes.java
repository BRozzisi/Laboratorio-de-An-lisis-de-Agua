package LabAnalisisAgua.etapa1;

import java.util.concurrent.LinkedBlockingQueue;
import LabAnalisisAgua.etapa2.Estacion;
import LabAnalisisAgua.auxiliares.Lista;

public class ArmadorLotes implements Runnable {
    private static final Muestra MUESTRA_FINAL = new Muestra("FIN", -1);
    private LinkedBlockingQueue<Muestra> muestrasEtiquetadas;
    private Estacion[] estaciones;
    private int cantTecnicos;
    private int loteSize;

    public ArmadorLotes(LinkedBlockingQueue<Muestra> muestrasEtiquetadas, Estacion[] estaciones, int cantTecnicos, int loteSize) {
        this.muestrasEtiquetadas = muestrasEtiquetadas;
        this.estaciones = estaciones;
        this.cantTecnicos = cantTecnicos;
        this.loteSize = loteSize;
    }

    public void run() {
        try {
            int tecnicosFinalizados = 0;
            int i = 0;
            Lista<Muestra> loteActual = new Lista<>();
            while (tecnicosFinalizados < cantTecnicos) {
                Muestra m = muestrasEtiquetadas.take();
                if (!m.equals(MUESTRA_FINAL)) {
                    loteActual.insertar(m, 1);
                    if (loteActual.longitud() == loteSize) {
                        estaciones[i].agregarLote(loteActual);
                        i = (i + 1) % estaciones.length;
                        loteActual = new Lista<>();
                    }
                } else {
                    tecnicosFinalizados++;
                }
            }
            if (loteActual.longitud() > 0) {
                estaciones[i].agregarLote(loteActual);
            }
            for (i = 0; i < estaciones.length; i++) {
                estaciones[i].terminarJornada();
            }
        } catch (InterruptedException e) {}
    }

    public void reiniciar() {
        muestrasEtiquetadas.clear();
    }
}
