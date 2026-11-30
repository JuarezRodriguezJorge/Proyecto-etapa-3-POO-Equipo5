package hospital.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Vista: ventana principal del simulador. Solo muestra información y expone sus botones;
 * no contiene ninguna regla del hospital.
 *
 * @author Grupo 7
 * @version 3.0
 */
public class VentanaHospital extends JFrame {

    private JLabel lblEstado;
    private JTextArea areaEventos;
    private JButton btnIniciar;
    private JButton btnBitacora;

    /**
     * Crea la ventana. Al abrir, "Iniciar simulación" está habilitado y "Generar bitácora" no.
     *
     * @param nombreHospital nombre del hospital, que se muestra en el título
     */
    public VentanaHospital(String nombreHospital) {
        super("Simulador de " + nombreHospital);

        this.lblEstado = new JLabel("Estado de la simulación: Sin iniciar");
        JPanel panelEstado = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelEstado.add(this.lblEstado);

        this.areaEventos = new JTextArea(22, 80);
        this.areaEventos.setEditable(false);
        JScrollPane desplazamiento = new JScrollPane(this.areaEventos);

        this.btnIniciar = new JButton("Iniciar simulación");
        this.btnBitacora = new JButton("Generar bitácora");
        this.btnBitacora.setEnabled(false);
        JPanel panelBotones = new JPanel(new FlowLayout());
        panelBotones.add(this.btnIniciar);
        panelBotones.add(this.btnBitacora);

        this.setLayout(new BorderLayout());
        this.add(panelEstado, BorderLayout.NORTH);
        this.add(desplazamiento, BorderLayout.CENTER);
        this.add(panelBotones, BorderLayout.SOUTH);

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.pack();
        this.setLocationRelativeTo(null);
    }

    /** @return botón "Iniciar simulación" */
    public JButton getBotonIniciar() {
        return this.btnIniciar;
    }

    /** @return botón "Generar bitácora" */
    public JButton getBotonBitacora() {
        return this.btnBitacora;
    }

    /**
     * Agrega una línea al área de texto y baja el desplazamiento hasta ella.
     *
     * @param linea acontecimiento a mostrar
     */
    public void agregarEvento(String linea) {
        this.areaEventos.append(linea + "\n");
        this.areaEventos.setCaretPosition(this.areaEventos.getDocument().getLength());
    }

    /** Borra el contenido del área de texto. */
    public void limpiarEventos() {
        this.areaEventos.setText("");
    }

    /**
     * Muestra el estado de la simulación.
     *
     * @param estado texto del estado
     */
    public void mostrarEstado(String estado) {
        this.lblEstado.setText("Estado de la simulación: " + estado);
    }

    /** @param habilitado true para habilitar el botón "Iniciar simulación" */
    public void habilitarIniciar(boolean habilitado) {
        this.btnIniciar.setEnabled(habilitado);
    }

    /** @param habilitado true para habilitar el botón "Generar bitácora" */
    public void habilitarBitacora(boolean habilitado) {
        this.btnBitacora.setEnabled(habilitado);
    }

    /**
     * Muestra un mensaje de notificación.
     *
     * @param mensaje texto a mostrar
     */
    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param mensaje texto a mostrar
     */
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
