package Logica;

public class Cliente {
    // Atributos
    private double tCola, tCobro;
    // Constructor recibe el tiempo de espera, y de cobro
    public Cliente(double tiempo, double tiempoCobro) {
        this.tCola = tiempo;
        this.tCobro = tiempoCobro;
    }
    // Getters
    public double getTiempoDeLlegada(){
        return tCola;
    }
    public double getTiempoDeCobro(){
        return tCobro;
    }
}
