package LabAnalisisAgua.auxiliares;

public class Lista<E> {
    private Nodo<E> cabecera;

    public Lista() {
        this.cabecera = null;
    }

    // Simulacro parcial

    /*public void eliminarApariciones(E x) {
        if (!esVacia()) {

            // Eliminar desde la cabecera mientras coincida
            while (this.cabecera != null && this.cabecera.getElem().equals(x)) {
                this.cabecera = this.cabecera.getEnlace();
            }

            Nodo aux = this.cabecera;

            while (aux != null && aux.getEnlace() != null) {
                if (aux.getEnlace().getElem().equals(x)) {
                    aux.setEnlace(aux.getEnlace().getEnlace());
                } else {
                    aux = aux.getEnlace();
                }
            }
        }
    }*/

    /*public void eliminarApariciones(Object x) {
        Nodo aux = this.cabecera;
        if (!esVacia()) {
            while (aux != null) {
                if (this.cabecera.getElem().equals(x)) {
                    this.cabecera = cabecera.getEnlace();
                } else {
                    if (aux.getEnlace().getElem().equals(x) ) {
                        aux.setEnlace(aux.getEnlace().getEnlace());
                    }
                }
                aux = aux.getEnlace();
            }
        }
    }

    // De vuelve una lista solo con los elem de la posicion multiplo de pos
    public Lista obtenerMultiplos(int multiplo) {
        Lista listaNueva = new Lista();
        Nodo original = this.cabecera; // Puntero para la Lista original
        Nodo aux = null; // Puntero para la nueva lista
        int pos = 1;

        while (original != null) {
            if (pos % multiplo == 0) {
                Nodo nodo = new Nodo(original.getElem());
                if (listaNueva.cabecera != null) {
                    aux.setEnlace(nodo);

                } else {
                    listaNueva.cabecera = nodo; // primer elemento

                }
                aux = nodo; // para pasar al sgte. nodo en el if
            }
            pos++;
            original = original.getEnlace();
        }

        return listaNueva;
    }*/

    public synchronized boolean esVacia() {
        return cabecera == null;
    }

    public synchronized int longitud() {
        int lon = 0;
        if (!this.esVacia()) {
            Nodo<E> aux = this.cabecera;
            while (aux != null) {
                lon++;
                aux = aux.getEnlace();
            }
        }
        return lon;
    }

    public synchronized boolean insertar(E nuevoElem, int pos) {
        // insertar el elem nuevo en la posicion pos
        // detecta y reporta error posicion invalida
        boolean exito = true;

        if (pos < 1 || pos > this.longitud() + 1) {
            exito = false;
        } else {
            if (pos == 1) { // crea un nuevo nodo y se enalaza en la cabecera
                this.cabecera = new Nodo<E>(nuevoElem, this.cabecera);
            } else { // avanza hasta el elem en posicion pos-1
                Nodo<E> aux = this.cabecera;
                int i = 1;
                while (i < pos - 1) {
                    aux = aux.getEnlace();
                    i++;
                }
                // crea el nodo y lo enlaza
                Nodo<E> nuevo = new Nodo<E>(nuevoElem, aux.getEnlace());
                aux.setEnlace(nuevo);
            }
        }
        // nunca hay un error de lista llena, entonces devuelve true
        return exito;
    }

    public synchronized boolean eliminar(int pos) {
        boolean exito = false;
        if (pos < 1 || pos > this.longitud()) {
            exito = false;
        } else {
            Nodo<E> aux = this.cabecera;
            if (pos == 1) {
                this.cabecera = this.cabecera.getEnlace();
            } else {
                int i = 1;
                while (i < pos - 1) {
                    aux = aux.getEnlace();
                    i++;
                } // aux hace referencia al nodo en posicion pos-1
                aux.setEnlace(aux.getEnlace().getEnlace());
                // se conecta el nodo referenciado en 2 posiciones mas
            }
            exito = true;
        }
        return exito;
    }

    public synchronized E recuperar(int pos) {
        // Devuelve el elem de la posicion pos
        E res = null;
        if (!this.esVacia()) {
            if (pos > 0 && pos < this.longitud() + 1) {
                // Importante: usar && para q no salga de rango
                Nodo<E> aux = this.cabecera;
                if (pos == 1) {
                    res = aux.getElem();
                } else {
                    int i = 1; // contador
                    while (i < pos) { // Recorre hasta que llega a i = pos
                        aux = aux.getEnlace();
                        i++;
                    }
                    res = aux.getElem();
                }
            }
        }
        return res;
    }

    public synchronized boolean cambiar(int pos, E nuevoElem) {
        boolean exito = false;
        if (!this.esVacia()){ 
            if ((pos > 0) && (pos <= this.longitud())) {
                Nodo<E> aux = this.cabecera;
                int i = 1;
                while (i < pos) { 
                    aux = aux.getEnlace();
                    i++;
                }
                aux.setElem(nuevoElem);
                exito = true;
            }
        }
        return exito;
    }

    public synchronized int localizar(E elem) {
        // Devuelve la posicion del elemento ingresado
        int pos = -1, i;
        Nodo<E> aux = this.cabecera; // aux para recorrer la Lista
        if (!this.esVacia()) {
            i = 1; // contador de la posiciones
            while (aux != null && pos == -1) {
                // pos solo cambia si se encuentra el elem y corta el while
                if (aux.getElem().equals(elem)) {
                    pos = i; // elem encontrado, devuelve pos
                } else {
                    i++;
                    aux = aux.getEnlace(); // Pasa al sgte. elem
                }
            }
        }
        return pos;
    }

    public synchronized void vaciar() {
        cabecera = null; // Garbage Collector de Java se deshace de los nodos no apuntados
    }

    public synchronized Lista<E> clone() {
        Lista<E> clon = new Lista<E>();
        if (!this.esVacia()) {
            clon.cabecera = new Nodo<E>(this.cabecera.getElem());
            Nodo<E> auxClon = clon.cabecera;
            Nodo<E> auxLista = this.cabecera.getEnlace();
            while (auxLista != null) {
                Nodo<E> nuevo = new Nodo<E>(auxLista.getElem());
                auxClon.setEnlace(nuevo);
                auxClon = nuevo;
                auxLista = auxLista.getEnlace();
            }
        }
        return clon;
    }

    public synchronized String toString() {
        if (esVacia()) {
            return "[]";
        }

        String s = "[";
        Nodo<E> aux = this.cabecera;
        while (aux != null) {
            s += aux.getElem().toString();
            aux = aux.getEnlace();
            if (aux != null) {
                s += ",";
            }
        }
        return s + "]";
    }

    public synchronized String toStringVert() {
        String s = "";
        if (this.esVacia()) {
            s = "[]";
        } else {
            Nodo<E> aux = this.cabecera;
            while (aux != null) {
                s += "[" + aux.getElem().toString() + "]\n";
                aux = aux.getEnlace();
            }
        }
        return s;
    }
    
    public synchronized void invertir() {
        if (!esVacia() && this.cabecera.getEnlace() != null) {
            Nodo<E> prev = null;
            Nodo<E> actual = this.cabecera;
            Nodo<E> siguiente;

            while (actual != null) {
                // Guardar referencia al siguiente
                siguiente = actual.getEnlace();
                // Invertir enlace
                actual.setEnlace(prev);
                // Avanzar punteros
                prev = actual;
                actual = siguiente;
            }
            // Al final, prev apunta al nuevo primer nodo
            this.cabecera = prev;
        }
    }
}
