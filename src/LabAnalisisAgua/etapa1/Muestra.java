package LabAnalisisAgua.etapa1;

/**
 * Entidad Pasiva
 */
public class Muestra {
    private String id;
    private int ml;

    public Muestra(String id, int cantMl) {
        this.id = id;
        this.ml = cantMl;
    }

    public Muestra(String id) {
        this(id, -1);
    }

    public String getId() {
        return this.id;
    }

    public void setMl(int cant) {
        this.ml = cant;
    }

    public boolean equals(Muestra otraMuestra) {
        return (this.id == otraMuestra.id);
    }

    public String toString() {
        return "(" + this.id + ", " + this.ml + "ml)";
    }
}
