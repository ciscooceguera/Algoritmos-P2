package Logica;

import java.util.Locale;
import java.util.Random;

public class SimulacionActualidad {
    // Parámetros
    private static final double LLEGADA_MIN = 0.5;
    private static final double LLEGADA_MAX = 1;
    private static final double TIEMPO_COBRO_MIN = 3;
    private static final double TIEMPO_COBRO_MAX = 5;
    private static final double T_MAX_LLEGADAS = 50;
    private static final int CAP_FILA_CAJA = 3;
    // Tiempos
    private double t = 0.0; // tiempo
    private double tProxLlegada;
    // Total de cajas
    private final int TOTAL_CAJAS = 12;
    // Cajas y clientes
    private Caja[] cajas;
    private ColaCircular<Cliente>[] colasPorCaja;
    // Mediciones
    private int clientesAtendidos = 0;
    private double sumaEsperas = 0.0;
    private double sumaCobros = 0.0;
    private final Random rng = new Random();
    // Control de la simulación
    private volatile double velocidad = 1.0;
    private Thread hilo;
    // Constructor inicia arreglos
    public SimulacionActualidad() {
        cajas = new Caja[TOTAL_CAJAS];
        colasPorCaja = new ColaCircular[TOTAL_CAJAS];
        iniciarCajas();
    }
    // Controla la velocidad de la simulación
    public void setVelocidad(double velocidad) {
        this.velocidad = Math.max(0.01, velocidad);
    }
    // Inicia el arreglo de cajas y de la cola de c/d uno
    public void iniciarCajas(){
        for (int i = 0; i < TOTAL_CAJAS; i++) {
            cajas[i] = new Caja(i);
            colasPorCaja[i] = new ColaCircular<>(1000);
            if (i < 4){
                cajas[i].abrir(0.0);
            }
        }
    }
    // Generación randoms
    // Genera un número aleatorio
    public double getNumRandom(double a, double b){
        return a + (b-a) * rng.nextDouble();
    }
    // Genera un número random para el tiempo de espera
    private double generarTiempoEspera(){
        return getNumRandom(LLEGADA_MIN, LLEGADA_MAX);
    }
    // Genera un número random para el tiempo de cobro
    private double generarTiempoCobros(){
        return getNumRandom(TIEMPO_COBRO_MIN, TIEMPO_COBRO_MAX);
    }
    /*
    * Ejecuta el hilo de simulación
     */
    public void comenzar(){
        hilo = new Thread(() -> {
            tProxLlegada = t + generarTiempoEspera();
            while (continuarSimulacion() && !Thread.currentThread().isInterrupted()){
                double tFinMin = getMinTiempoDeCobro();
                double tSiguiente = Math.min(tProxLlegada, tFinMin);
                double tPrev = t;
                if (tSiguiente > T_MAX_LLEGADAS) {
                    long pausaMs = (long) Math.max(1, (T_MAX_LLEGADAS - t) / velocidad * 1000);
                    try { Thread.sleep(pausaMs); } catch (InterruptedException e) { return; }
                    t = T_MAX_LLEGADAS;
                } else {
                    t = tSiguiente;
                    if (t == tProxLlegada){
                        procesarLlegada();
                    } else {
                        procesarFinCobro();
                    }
                    long pausaMs = (long) Math.max(1, (t - tPrev) / velocidad * 1000);
                    try { Thread.sleep(pausaMs); } catch (InterruptedException e) { return; }
                }
            }
            // Depuración
            imprimirResumen();
        }, "sim-thread");
        hilo.start();
    }
    /*
     * Evalúa si la simulación debe continuar, si se excede el tiempo de simulación retorna falso,
     * si el próximo tiempo de llegada es diferente de positivo también continúa, ya que lo utilizo como
     * una flag.
     */
    public boolean continuarSimulacion(){
        if (t >= T_MAX_LLEGADAS) return false;
        if (tProxLlegada != Double.POSITIVE_INFINITY) return true;
        for (int i = 0; i < TOTAL_CAJAS; i++) {
            if ((cajas[i].estaAbierta() && cajas[i].estaOcupada()) || colasPorCaja[i].size() > 0) return true;
        }
        return false;
    }
    /*
    * Abre la siguiente caja, si todas está abierta retorna -1
     */
    private int abrirCajaSiguiente(){
        for (int i = 0; i < TOTAL_CAJAS; i++) {
            if (!cajas[i].estaAbierta()){
                cajas[i].abrir(t);
                return i;
            }
        }
        return -1;
    }
    /*
    * Se iguala el tiempo a un tiempo positivo infinito, que es el que manejo como
    * flag, se obtiene el tiempo mínimo de cobro de todas las cajas, y se retorna el menor
     */
    private double getMinTiempoDeCobro(){
        double minTiempoDeCobro = Double.POSITIVE_INFINITY;
        for (Caja caja : cajas) {
            if (caja.estaAbierta()) {
                minTiempoDeCobro = Math.min(minTiempoDeCobro, caja.getTiempoFinCobro());
            }
        }
        return minTiempoDeCobro;
    }
    /*
    * Retorna el índice de la caja próxima con lugares disponibles
     */
    private int getIdxCajaLibre(){
        for (int i = 0; i < TOTAL_CAJAS; i++){
            if (cajas[i].estaAbierta() && !cajas[i].estaOcupada()) {
                return i;
            }
        }
        return -1;
    }
    /*
    * Procesa la entrada de un cliente nuevo a caja, siempre y cuando
    * no se exceda el tiempo de simulación, en dicho caso, se retorna
    * un infinito positivo, el cual se maneja como bandera
     */
    private void procesarLlegada(){
        Cliente cliente = new Cliente(t, generarTiempoCobros());

        int idxCajaLibre = getIdxCajaLibre();
        if (idxCajaLibre != -1) {
            cajas[idxCajaLibre].iniciarCobro(t, cliente.getTiempoDeCobro());
            sumaCobros += cliente.getTiempoDeCobro();
        }else{
            int idx = getIdxCajaAbiertaColaMin();
            if (idx == -1) {
                idx = abrirCajaSiguiente();
                if (idx ==-1) {
                    idx = 0;
                }
            }else{
                if (colasPorCaja[idx].size() >= CAP_FILA_CAJA) {
                    int nuevaCaja = abrirCajaSiguiente();
                    if (nuevaCaja != -1){
                        idx = getIdxCajaAbiertaColaMin();
                    }
                }
            }
            colasPorCaja[idx].agregarCircular(cliente);
        }
        if (t < T_MAX_LLEGADAS){
            tProxLlegada = t + generarTiempoEspera();
            if (tProxLlegada > T_MAX_LLEGADAS){
                tProxLlegada = Double.POSITIVE_INFINITY;
            }
        }else{
            tProxLlegada = Double.POSITIVE_INFINITY;
        }
    }
    /*
    * Lleva a cabo el proceso de fin de cobro, se recorren todas las cajas,
    * busca la caja con el tiempo de fin de cobro mínimo,
    * si no encuentra ninguna acaba el el flujo de la función
    * ejecuta el cobro en la caja correspondiente, incrementa el contador de clientes,
    * se incrementan contadores de tiempo, y se inicia un nuevo cobro en la caja
     */
    private void procesarFinCobro(){
        int idxFin = -1;
        double tf = Double.POSITIVE_INFINITY;
        for (int i = 0; i < TOTAL_CAJAS; i++) {
            if (cajas[i].estaAbierta() && cajas[i].getTiempoFinCobro() <tf){
                tf = cajas[i].getTiempoFinCobro();
                idxFin = i;
            }
        }
        if (idxFin == -1) {
            return;
        }
        cajas[idxFin].terminarCobro();
        clientesAtendidos++;
        if (!colasPorCaja[idxFin].estaVacia()){
            Cliente cliente = colasPorCaja[idxFin].eliminarCircular();
            sumaEsperas += (t - cliente.getTiempoDeLlegada());
            sumaCobros += cliente.getTiempoDeCobro();
            cajas[idxFin].iniciarCobro(t, cliente.getTiempoDeCobro());
        }
    }
    // Imprime en consola
    private void imprimirResumen() {
        System.out.println("\n==== RESUMEN (Actualidad) ====");
        System.out.printf(Locale.US, "Tiempo simulado: %.2f min%n", t);
        System.out.printf(Locale.US, "Clientes atendidos: %d%n", clientesAtendidos);
        if (clientesAtendidos > 0) {
            System.out.printf(Locale.US, "Espera promedio: %.3f min%n", (sumaEsperas / clientesAtendidos));
            System.out.printf(Locale.US, "Servicio promedio: %.3f min%n", (sumaCobros / clientesAtendidos));

        }
    }
    // Retorna un string con la info. de la simulación
    public String getResumen(){
        StringBuilder resumen = new StringBuilder();
        resumen.append("\n==== RESUMEN (Actualidad) ====\n");
        resumen.append(String.format(Locale.US, "Tiempo simulado: %.2f min%n", t));
        resumen.append(String.format(Locale.US, "Clientes atendidos: %d%n", clientesAtendidos));
        if (clientesAtendidos > 0) {
            resumen.append(String.format(Locale.US, "Espera promedio: %.3f min%n", (sumaEsperas / clientesAtendidos)));
            resumen.append(String.format(Locale.US, "Servicio promedio: %.3f min%n", (sumaCobros / clientesAtendidos)));
            resumen.append("\n=== Resumen por caja ===\n");
            int count = 0;
            for (Caja caja : cajas) {
                count++;
                resumen.append("Caja ").append(count + ", Clientes: " + caja.getClientesAtendidos() + ", ").
                        append(String.format(Locale.US, " %.3f min%n", (caja.getTiempo(t))));

            }
        }
        return resumen.toString();
    }
    // Regresa el índice de la caja con la cola más chica
    private int getIdxCajaAbiertaColaMin(){
        int idx = -1, mejor = Integer.MAX_VALUE;
        for (int i = 0; i < TOTAL_CAJAS; i++) {
            if (!cajas[i].estaAbierta()) {
                continue;
            }
            int tam = colasPorCaja[i].size();
            if (tam < mejor) {
                mejor = tam;
                idx = i;
            }
        }
        return idx;
    }
    // Retorna el tiempo
    public double getTiempo(){
        return t;
    }
    // Retorna un arreglo del número de clientes por caja
    public int[] getNumClientesPorCaja(){
        int[] numClientesPorCaja = new int[TOTAL_CAJAS];
        for (int i = 0; i < TOTAL_CAJAS; i++) {
            int atendiendo = (cajas[i].estaAbierta() && cajas[i].estaOcupada()) ? 1 : 0;
            numClientesPorCaja[i] = atendiendo + colasPorCaja[i].size();
        }
        return numClientesPorCaja;
    }

}
