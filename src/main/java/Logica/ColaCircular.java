package Logica;

public class ColaCircular<T> {
    private T[] colaCircular;
    private int cabeza, cola,size;
    public ColaCircular(int size) {
        colaCircular = (T[]) new Object[size];
        cabeza = 0;
        cola = 0;
        this.size = 0;
    }
    public boolean estaVacia(){
        return size == 0;
    }
    public boolean estaLlena(){
        return size == colaCircular.length;
    }
    public int size(){
        return size;
    }
    public void agregarCircular(T elemento){
        if (estaLlena()) {
            System.out.println("Desbordamiento");
            return;
        }
        colaCircular[cola] = elemento;
        cola = (cola + 1) % colaCircular.length;
        size++;
    }
    public T eliminarCircular(){
        if (estaVacia()) {
            System.out.println("Subdesbordamiento");
            return null;
        }
        T elemento = colaCircular[cabeza];
        colaCircular[cabeza] = null;
        cabeza = (cabeza + 1) % colaCircular.length;
        size--;
        return elemento;
    }
    public T peek(){
        return estaVacia() ? null : colaCircular[cabeza];
    }
}
