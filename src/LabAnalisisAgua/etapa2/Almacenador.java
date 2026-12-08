package LabAnalisisAgua.etapa2;

public class Almacenador implements Runnable {
    private Estacion estacion;

    public Almacenador(Estacion e) {
        this.estacion = e;
    }

    public void run() {
        boolean continua = true;
        try {
            while (continua) {
                continua = estacion.ponerMuestrasBandeja();
            }
        } catch (InterruptedException e) {}
    }
}
