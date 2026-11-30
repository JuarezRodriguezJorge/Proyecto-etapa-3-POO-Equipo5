package hospital.modelo.excepciones;

/**
 * Se lanza cuando se intenta generar la bitácora sin que la simulación haya finalizado satisfactoriamente.
 *
 * @author Grupo 7
 * @version 3.0
 */
public class SimulacionNoFinalizadaException extends Exception {

    /**
     * @param mensaje descripción de la situación que originó la excepción
     */
    public SimulacionNoFinalizadaException(String mensaje) {
        super(mensaje);
    }
}
