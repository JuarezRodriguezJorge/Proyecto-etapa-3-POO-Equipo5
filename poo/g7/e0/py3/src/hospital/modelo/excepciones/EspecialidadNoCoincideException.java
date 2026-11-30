package hospital.modelo.excepciones;

/**
 * Se lanza cuando se intenta asignar un paciente a un médico o enfermero cuya especialidad no corresponde con la que el paciente requiere.
 *
 * @author Grupo 7
 * @version 3.0
 */
public class EspecialidadNoCoincideException extends Exception {

    /**
     * @param mensaje descripción de la situación que originó la excepción
     */
    public EspecialidadNoCoincideException(String mensaje) {
        super(mensaje);
    }
}
