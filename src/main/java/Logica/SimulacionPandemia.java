package Logica;

import java.util.Locale;
import java.util.Random;

public class SimulacionPandemia {
    // Constantes de simulación
    private static final double LLEGADA_MIN = 0.5;
    private static final double LLEGADA_MAX = 1;
    private static final double TIEMPO_COBRO_MIN = 3;
    private static final double TIEMPO_COBRO_MAX = 5;
    private static final double T_MAX_LLEGADAS = 50;
    private static final int TOTAL_CAJAS = 12;
    private static final int CAP_FILA_CAJA = 3;
    // Parámetros simulación
    private double t = 0.0;
    private double tProxLlegada;
    // Cajas
    private final Caja[] cajas;
    private final ColaCircular<Cliente>[] colasPorCaja;
    private final ColaCircular<Cliente> colaGlobal;
    // Métricas
    private int clientesAtendidos = 0;
    private double sumaEsperas = 0.0;
    private double sumaCobros = 0.0;
    private final Random rng = new Random();
    // Controladores para la velocidad de simulación
    private volatile double velocidad = 1.0;
    private Thread hilo;
    public SimulacionPandemia() {
        cajas = new Caja[TOTAL_CAJAS];
        colasPorCaja = new ColaCircular[TOTAL_CAJAS];
        colaGlobal = new ColaCircular<>(100000);
        iniciarCajas();
    }
    // Controla la velocidad de la simulación
    public void setVelocidad(double velocidad) {
        this.velocidad = Math.max(0.01, velocidad);
    }
    // Inicializa las cajas
    private void iniciarCajas(){
        for (int i = 0; i < TOTAL_CAJAS; i++) {
            cajas[i] = new Caja(i);
            colasPorCaja[i] = new ColaCircular<>(CAP_FILA_CAJA);
            if (i < 4) cajas[i].abrir(0.0);
        }
    }
    // Generación randoms
    // Genera un número aleatorio
    private double getNumRandom(double a, double b){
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
            imprimirResumen();
        }, "sim-pandemia");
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
        if (!colaGlobal.estaVacia()) return true;
        for (int i = 0; i < TOTAL_CAJAS; i++) {
            if ((cajas[i].estaAbierta() && cajas[i].estaOcupada()) || colasPorCaja[i].size() > 0) return true;
        }
        return false;
    }
    /*
    * Retorna la caja con el menor tiempo de cobro actual
     */
    private double getMinTiempoDeCobro(){
        double minTiempoDeCobro = Double.POSITIVE_INFINITY;
        for (Caja caja : cajas) if (caja.estaAbierta()) minTiempoDeCobro = Math.min(minTiempoDeCobro, caja.getTiempoFinCobro());
        return minTiempoDeCobro;
    }
    // Retorna el tamaño de la cola global
    public int getColaSize(){
        return colaGlobal.size();
    }
    // Abre la caja cerrada más próxima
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
     * Si la caja está abierta y ocupada, hay un cliente en servicio,
     * retorna el total asignado en caja (0/1) + en cola
     */
    private int asignadosEnCaja(int i){
        int atendiendo = (cajas[i].estaAbierta() && cajas[i].estaOcupada()) ? 1 : 0;
        return atendiendo + colasPorCaja[i].size();
    }
    /*
    * Regresa el índice del arreglo de la caja con el menor número de clientes y con espacio disponible
    * retorna índice o -1
     */
    private int idxCajaConEspacioMin(){
        int mejor = -1;
        int max = Integer.MAX_VALUE;
        for (int i = 0; i < TOTAL_CAJAS; i++) {
            if (!cajas[i].estaAbierta()) continue;
            int asignados = asignadosEnCaja(i);
            if (asignados < 1 + CAP_FILA_CAJA && asignados < max) { max = asignados; mejor = i; }
        }
        return mejor;
    }
    /*
    * Mientras haya clientes en la cola global, los asigna a la mejor caja;
    * si está libre, inicia cobro sino los encola
     */
    private void balancearDesdeGlobal(){
        while (!colaGlobal.estaVacia()) {
            int idx = idxCajaConEspacioMin();
            if (idx == -1) break;
            if (!cajas[idx].estaOcupada()) {
                Cliente c = colaGlobal.eliminarCircular();
                sumaEsperas += (t - c.getTiempoDeLlegada());
                sumaCobros += c.getTiempoDeCobro();
                cajas[idx].iniciarCobro(t, c.getTiempoDeCobro());
            } else {
                if (colasPorCaja[idx].size() < CAP_FILA_CAJA) {
                    colasPorCaja[idx].agregarCircular(colaGlobal.eliminarCircular());
                } else break;
            }
        }
    }
    /*
    * Evalúa si todas las cajas están llenas
     */
    private boolean todasAbiertasLlenas(){
        for (int i = 0; i < TOTAL_CAJAS; i++) {
            if (cajas[i].estaAbierta() && asignadosEnCaja(i) < 1 + CAP_FILA_CAJA) return false;
        }
        return true;
    }
    /*
     * Procesa la entrada de un cliente nuevo a caja, siempre y cuando
     * no se exceda el tiempo de simulación, en dicho caso, se retorna
     * un infinito positivo, el cual se maneja como bandera
     */
    private void procesarLlegada(){
        Cliente cliente = new Cliente(t, generarTiempoCobros());
        colaGlobal.agregarCircular(cliente);
        balancearDesdeGlobal();
        if (!colaGlobal.estaVacia() && todasAbiertasLlenas()) {
            int n = abrirCajaSiguiente();
            if (n != -1) balancearDesdeGlobal();
        }
        if (t < T_MAX_LLEGADAS){
            tProxLlegada = t + generarTiempoEspera();
            if (tProxLlegada > T_MAX_LLEGADAS) tProxLlegada = Double.POSITIVE_INFINITY;
        } else {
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
            if (cajas[i].estaAbierta() && cajas[i].getTiempoFinCobro() < tf){
                tf = cajas[i].getTiempoFinCobro();
                idxFin = i;
            }
        }
        if (idxFin == -1) return;
        cajas[idxFin].terminarCobro();
        clientesAtendidos++;
        if (!colasPorCaja[idxFin].estaVacia()) {
            Cliente c = colasPorCaja[idxFin].eliminarCircular();
            sumaEsperas += (t - c.getTiempoDeLlegada());
            sumaCobros += c.getTiempoDeCobro();
            cajas[idxFin].iniciarCobro(t, c.getTiempoDeCobro());
        } else if (!colaGlobal.estaVacia()) {
            Cliente c = colaGlobal.eliminarCircular();
            sumaEsperas += (t - c.getTiempoDeLlegada());
            sumaCobros += c.getTiempoDeCobro();
            cajas[idxFin].iniciarCobro(t, c.getTiempoDeCobro());
        }
        if (!colaGlobal.estaVacia() && todasAbiertasLlenas()) {
            int n = abrirCajaSiguiente();
            if (n != -1) balancearDesdeGlobal();
        } else {
            balancearDesdeGlobal();
        }
    }
    // Imprime en consola
    private void imprimirResumen() {
        System.out.println("\n==== RESUMEN (Pandemia) ====");
        System.out.printf(Locale.US, "Tiempo simulado: %.2f min%n", t);
        System.out.printf(Locale.US, "Clientes atendidos: %d%n", clientesAtendidos);
        if (clientesAtendidos > 0) {
            System.out.printf(Locale.US, "Espera promedio: %.3f min%n", (sumaEsperas / clientesAtendidos));
            System.out.printf(Locale.US, "Servicio promedio: %.3f min%n", (sumaCobros / clientesAtendidos));
        }
    }
    // Retorna una cadena con la info. de simulación
    public String getResumen(){
        StringBuilder resumen = new StringBuilder();
        resumen.append("\n==== RESUMEN (Pandemia) ====\n");
        resumen.append(String.format(Locale.US, "Tiempo simulado: %.2f min%n", t));
        resumen.append(String.format(Locale.US, "Clientes atendidos: %d%n", clientesAtendidos));
        if (clientesAtendidos > 0) {
            resumen.append(String.format(Locale.US, "Espera promedio: %.3f min%n", (sumaEsperas / clientesAtendidos)));
            resumen.append(String.format(Locale.US, "Servicio promedio: %.3f min%n", (sumaCobros / clientesAtendidos)));
        }
        resumen.append("\n=== Resumen por caja ===\n");
        int count = 0;
        for (Caja caja : cajas) {
            count++;
            resumen.append("Caja ").append(count + ", Clientes: " + caja.getClientesAtendidos() + ", ").
                    append(String.format(Locale.US, " %.3f min%n", (caja.getTiempo(t))));

        }
        return resumen.toString();
    }
    // Retorna tiempo
    public double getTiempo(){ return t; }
    // Retorna un arreglo del número de clientes por caja
    public int[] getNumClientesPorCaja(){
        int[] arr = new int[TOTAL_CAJAS];
        for (int i = 0; i < TOTAL_CAJAS; i++) {
            int atendiendo = (cajas[i].estaAbierta() && cajas[i].estaOcupada()) ? 1 : 0;
            int cola = colasPorCaja[i].size();
            int n = atendiendo + cola;
            if (n > 1 + CAP_FILA_CAJA) n = 1 + CAP_FILA_CAJA;
            if (n < 0) n = 0;
            arr[i] = n;
        }
        return arr;
    }
}
