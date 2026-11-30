package hospital.controlador;

import hospital.modelo.excepciones.BitacoraException;
import hospital.modelo.excepciones.SimulacionEnEjecucionException;
import hospital.modelo.excepciones.SimulacionNoFinalizadaException;
import hospital.modelo.interfaces.ObservadorSimulacion;
import hospital.modelo.simulacion.SimulacionHospitalaria;
import hospital.vista.VentanaHospital;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.SwingUtilities;

/**
 * Controlador: atiende los botones de la Vista, le pide las operaciones al Modelo y
 * actualiza la Vista cuando el Modelo le avisa (es el observador de la simulación).
 *
 * @author Grupo 7
 * @version 3.0
 */
public class ControladorHospital implements ActionListener, ObservadorSimulacion {

    private SimulacionHospitalaria modelo;
    private VentanaHospital vista;

    /**
     * Conecta el Modelo con la Vista.
     *
     * @param modelo simulación del hospital
     * @param vista ventana del simulador
     */
    public ControladorHospital(SimulacionHospitalaria modelo, VentanaHospital vista) {
        this.modelo = modelo;
        this.vista = vista;
        this.modelo.agregarObservador(this);
        this.vista.getBotonIniciar().addActionListener(this);
        this.vista.getBotonBitacora().addActionListener(this);
        this.vista.mostrarEstado(this.modelo.getEstado());
    }

    /**
     * Se ejecuta cuando el usuario presiona un botón.
     *
     * @param e evento del botón
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == this.vista.getBotonIniciar()) {
            this.iniciarSimulacion();
        } else if (e.getSource() == this.vista.getBotonBitacora()) {
            this.generarBitacora();
        }
    }

    private void iniciarSimulacion() {
        this.vista.habilitarIniciar(false);
        this.vista.habilitarBitacora(false);
        this.vista.limpiarEventos();
        try {
            this.modelo.iniciar();
        } catch (SimulacionEnEjecucionException ex) {
            this.vista.mostrarError(ex.getMessage());
        }
    }

    private void generarBitacora() {
        try {
            String ruta = this.modelo.generarBitacora();
            this.vista.mostrarMensaje("Bitácora generada correctamente en:\n" + ruta);
        } catch (SimulacionNoFinalizadaException ex) {
            this.vista.mostrarError(ex.getMessage());
        } catch (BitacoraException ex) {
            this.vista.mostrarError(ex.getMessage());
        }
    }

    // --- Avisos del Modelo (llegan desde hilos de la simulación) ---

    @Override
    public void nuevoEvento(String evento) {
        SwingUtilities.invokeLater(new ActualizarVista(this.vista, ActualizarVista.EVENTO, evento));
    }

    @Override
    public void cambioEstado(String estado) {
        SwingUtilities.invokeLater(new ActualizarVista(this.vista, ActualizarVista.ESTADO, estado));
    }

    @Override
    public void simulacionFinalizada(boolean exitosa) {
        int tipo = ActualizarVista.FIN_CON_ERRORES;
        if (exitosa) {
            tipo = ActualizarVista.FIN_EXITOSO;
        }
        SwingUtilities.invokeLater(new ActualizarVista(this.vista, tipo, ""));
    }
}
