package hospital.modelo.simulacion;

import hospital.modelo.pacientes.Paciente;
import hospital.modelo.personal.Enfermero;
import java.util.Random;

/**
 * Tarea (Runnable) del tratamiento de UN paciente por su enfermero.
 * Espera (wait) a que el paciente termine su consulta y entonces lo trata.
 * Como un enfermero tiene máximo 3 pacientes, nunca hay más de 3 de estas tareas
 * al mismo tiempo para el mismo enfermero.
 *
 * @author Grupo 7
 * @version 3.0
 */
class TareaTratamiento implements Runnable {

    private SimulacionHospitalaria simulacion;
    private Enfermero enfermero;
    private Paciente paciente;
    private Random aleatorio;

    /**
     * @param simulacion simulación a la que pertenece la tarea
     * @param enfermero enfermero que dará el tratamiento
     * @param paciente paciente que lo recibirá
     */
    TareaTratamiento(SimulacionHospitalaria simulacion, Enfermero enfermero, Paciente paciente) {
        this.simulacion = simulacion;
        this.enfermero = enfermero;
        this.paciente = paciente;
        this.aleatorio = new Random();
    }

    /** Cuerpo del hilo: espera la consulta, da el tratamiento (espera simulada) y lo termina. */
    @Override
    public void run() {
        Object candado = this.simulacion.getCandado();
        try {
            synchronized (candado) {
                while (this.paciente.getEstado() != Paciente.CONSULTADO && !this.simulacion.hayError()) {
                    candado.wait();
                }
                if (this.simulacion.hayError()) {
                    return;
                }
                if (!this.enfermero.darTratamiento(this.paciente)) {
                    this.simulacion.registrarError("No se pudo iniciar el tratamiento de "
                            + this.paciente.getNombreCompleto() + " con " + this.enfermero.getNombre());
                    return;
                }
                this.simulacion.registrarEvento("INICIO DE TRATAMIENTO  | " + this.simulacion.describir(this.paciente));
            }
            Thread.sleep(400 + this.aleatorio.nextInt(600));
            synchronized (candado) {
                this.enfermero.finalizarTratamiento(this.paciente);
                this.simulacion.registrarEvento("FIN DE TRATAMIENTO     | " + this.simulacion.describir(this.paciente));
                candado.notifyAll();
            }
        } catch (InterruptedException e) {
            this.simulacion.registrarError("Interrupción durante el tratamiento de "
                    + this.paciente.getNombreCompleto() + " con el enfermero " + this.enfermero.getNombre());
        }
    }
}
