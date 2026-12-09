package LabAnalisisAgua.etapa2;

public class Almacenador implements Runnable {
    private Estacion estacion;

    public Almacenador(Estacion e) {
        this.estacion = e;
    }

    public void run() {
        boolean continua = estacion.quedaJornada();
        int i = 1;
        try {
            while (continua) {
                continua = estacion.ponerMuestrasBandeja(i);
                i++;
            }
        } catch (InterruptedException e) {}
    }
}
