package Logica;

public class Caja {
    // Atributos
    private final int id;
    private final int numCaja;
    private boolean abierta;
    private boolean ocupada;
    private int clientesAtendidos;
    // Tiempo
    private double tFinCobro = Double.POSITIVE_INFINITY;
    private double tAbiertaDesde = Double.NaN;
    private double tAbiertaAcum = 0.0;
    // Constructor
    public Caja(int numCaja){
        this.numCaja = numCaja;
        this.id = numCaja;
        this.abierta = false;
    }
    // Abrir caja
    public void abrir() { abrir(0.0); }
    // Abrir caja recibiendo el tiempo en el que se abrió
    public void abrir(double t){
        if (!abierta) {
            abierta = true;
            tAbiertaDesde = t;
        }
    }
    // Retorna si está abierta
    public boolean estaAbierta(){
        return abierta;
    }
    // Retorna si está en cobro
    public boolean estaOcupada(){
        return ocupada;
    }
    // Retorna el tiempo de fin de cobro actual
    public double getTiempoFinCobro(){
        return tFinCobro;
    }
    // Inicia un nuevo cobro, recibe el momento (segundos) actual y la duración
    public void iniciarCobro(double tiempoActual, double duracion){
        ocupada = true;
        tFinCobro = tiempoActual + duracion;
    }
    // Termina el cobro, reinicia banderas, incrementa contadores
    public void terminarCobro(){
        ocupada = false;
        tFinCobro = Double.POSITIVE_INFINITY;
        clientesAtendidos++;
    }
    public double getTiempo(double tiempoActual) {
        if (abierta) {
            return tiempoActual - tAbiertaDesde;
        } else {
            return tAbiertaAcum;
        }
    }
    public int getClientesAtendidos() {
        return clientesAtendidos;
    }
}