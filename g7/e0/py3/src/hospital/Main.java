package hospital;

import hospital.controlador.ControladorHospital;
import hospital.modelo.simulacion.SimulacionHospitalaria;
import hospital.vista.VentanaHospital;

/**
 * Programa principal del simulador hospitalario (Etapa 3).
 * Crea el Modelo, la Vista y el Controlador dentro del hilo de Swing.
 *
 * @author Grupo 7
 * @version 3.0
 */
public class Main implements Runnable {

    /** Arma el patrón MVC y muestra la ventana. */
    @Override
    public void run() {
        SimulacionHospitalaria modelo = new SimulacionHospitalaria();
        VentanaHospital vista = new VentanaHospital("Hospital General POO");
        new ControladorHospital(modelo, vista);
        vista.setVisible(true);
    }

    /**
     * @param args no se usan
     */
    public static void main(String[] args) {
        // Nombre calificado (Fully Qualified Name) en lugar de import
        javax.swing.SwingUtilities.invokeLater(new Main());
    }
}
