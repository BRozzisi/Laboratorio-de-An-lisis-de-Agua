package LabAnalisisAgua.auxiliares;

public class Nodo<E> {

    private E elem;
    private Nodo<E> enlace;

    // Constructor
    
    public Nodo(E unElem) {
        this.elem = unElem;
        this.enlace = null;
    }

    public Nodo(E unElem, Nodo<E> unEnlace) {
        this.elem = unElem;
        this.enlace = unEnlace;
    }

    // Modificadoras
    public void setElem(E elem) {
        this.elem = elem;
    }

    public void setEnlace(Nodo<E> enlace) {
        this.enlace = enlace;
    }

    // Observadoras
    public E getElem() {
        return elem;
    }

    public Nodo<E> getEnlace() {
        return enlace;
    }
}
