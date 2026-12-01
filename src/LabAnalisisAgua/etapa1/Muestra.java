package LabAnalisisAgua.etapa1;

/**
 * Entidad Pasiva
 */
public class Muestra {
    private String id;
    private int ml;

    public Muestra (String id, int cantMl) {
        this.id = id;
        this.ml = cantMl;
    }

    public String getId() {
        return this.id;
    }

    public boolean equals(Muestra otraMuestra) {
        return (this.id == otraMuestra.id);
    }

    public String toString() {
        return "(" + this.id + ", " + this.ml + "ml)";
    }
}
