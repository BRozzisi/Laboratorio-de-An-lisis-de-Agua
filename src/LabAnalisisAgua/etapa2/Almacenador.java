package LabAnalisisAgua.etapa2;

public class Almacenador implements Runnable {
    private Estacion estacion;

    public Almacenador(Estacion e) {
        this.estacion = e;
    }

    public void run() {
        try {
            boolean continua = true;
            int i = 1;
            while (continua) {
                continua = estacion.ponerMuestrasBandeja(i);
                i++;
            }
            estacion.cerrarEstacion();
        } catch (InterruptedException e) {}
    }
}
