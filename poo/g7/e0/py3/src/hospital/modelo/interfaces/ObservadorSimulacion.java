package hospital.modelo.interfaces;

/**
 * Patrón Observer. Quien implemente esta interfaz recibe los avisos de la
 * simulación sin que el Modelo conozca a la Vista (el Modelo no usa Swing).
 *
 * @author Grupo 7
 * @version 3.0
 */
public interface ObservadorSimulacion {

    /**
     * Se llama cada vez que ocurre un acontecimiento en la simulación.
     *
     * @param evento línea de la bitácora (con hora)
     */
    void nuevoEvento(String evento);

    /**
     * Se llama cuando cambia el estado de la simulación.
     *
     * @param estado nuevo estado (por ejemplo "En ejecución")
     */
    void cambioEstado(String estado);

    /**
     * Se llama una sola vez, cuando todos los hilos terminaron.
     *
     * @param exitosa true si todos los pacientes concluyeron su atención sin errores
     */
    void simulacionFinalizada(boolean exitosa);
}
