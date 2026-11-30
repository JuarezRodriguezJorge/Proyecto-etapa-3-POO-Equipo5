package hospital.modelo.excepciones;

/**
 * Se lanza cuando se intenta iniciar una simulación mientras ya existe otra en ejecución.
 *
 * @author Grupo 7
 * @version 3.0
 */
public class SimulacionEnEjecucionException extends Exception {

    /**
     * @param mensaje descripción de la situación que originó la excepción
     */
    public SimulacionEnEjecucionException(String mensaje) {
        super(mensaje);
    }
}
