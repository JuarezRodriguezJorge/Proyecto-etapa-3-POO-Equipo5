package hospital.modelo.excepciones;

/**
 * Se lanza cuando se intenta superar el límite de pacientes de un médico (10) o de un enfermero (3).
 *
 * @author Grupo 7
 * @version 3.0
 */
public class LimitePacientesException extends Exception {

    /**
     * @param mensaje descripción de la situación que originó la excepción
     */
    public LimitePacientesException(String mensaje) {
        super(mensaje);
    }
}
