package hospital.modelo.excepciones;

/**
 * Se lanza cuando ocurre un error al crear o escribir el archivo de la bitácora.
 *
 * @author Grupo 7
 * @version 3.0
 */
public class BitacoraException extends Exception {

    /**
     * @param mensaje descripción de la situación que originó la excepción
     */
    public BitacoraException(String mensaje) {
        super(mensaje);
    }

    /**
     * @param mensaje descripción de la situación que originó la excepción
     * @param causa excepción original (por ejemplo, un IOException)
     */
    public BitacoraException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
