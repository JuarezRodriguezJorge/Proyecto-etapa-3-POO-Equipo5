package hospital.controlador;

import hospital.vista.VentanaHospital;

/**
 * Tarea (Runnable) que se ejecuta en el hilo de Swing para actualizar la ventana.
 * Los hilos de la simulación NO tocan la ventana directamente; le piden al hilo de Swing
 * que lo haga mediante javax.swing.SwingUtilities.invokeLater.
 *
 * @author Grupo 7
 * @version 3.0
 */
class ActualizarVista implements Runnable {

    /** Agregar un acontecimiento al área de texto. */
    static final int EVENTO = 0;
    /** Cambiar el texto del estado. */
    static final int ESTADO = 1;
    /** La simulación terminó satisfactoriamente. */
    static final int FIN_EXITOSO = 2;
    /** La simulación terminó con errores. */
    static final int FIN_CON_ERRORES = 3;

    private VentanaHospital vista;
    private int tipo;
    private String texto;

    /**
     * @param vista ventana a actualizar
     * @param tipo qué actualización hacer (EVENTO, ESTADO, FIN_EXITOSO o FIN_CON_ERRORES)
     * @param texto texto asociado a la actualización
     */
    ActualizarVista(VentanaHospital vista, int tipo, String texto) {
        this.vista = vista;
        this.tipo = tipo;
        this.texto = texto;
    }

    @Override
    public void run() {
        switch (this.tipo) {
            case EVENTO:
                this.vista.agregarEvento(this.texto);
                break;
            case ESTADO:
                this.vista.mostrarEstado(this.texto);
                break;
            case FIN_EXITOSO:
                this.vista.habilitarIniciar(true);
                this.vista.habilitarBitacora(true);
                this.vista.mostrarMensaje("La simulación finalizó satisfactoriamente.\n"
                        + "Ya puedes generar la bitácora.");
                break;
            case FIN_CON_ERRORES:
                this.vista.habilitarIniciar(true);
                this.vista.mostrarError("La simulación finalizó con errores.\n"
                        + "No se puede generar la bitácora.");
                break;
            default:
                break;
        }
    }
}
