package Logica;

public class Cola<T> {
    private T[] cola;
    private int size;
    private int fin, inicio;
    public Cola(){
        cola = (T[]) new Object[1000];
        inicio = -1;
        fin = -1;
    }
    public void offer(T dato){
    }
    public T peek(){
        return null;
    }
    public T poll(){
        return null;
    }
}