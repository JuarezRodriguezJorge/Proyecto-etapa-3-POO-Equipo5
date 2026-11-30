package hospital.modelo.simulacion;

import hospital.modelo.pacientes.Paciente;
import hospital.modelo.personal.Medico;
import java.util.ArrayList;
import java.util.Random;

/**
 * Tarea (Runnable) de un médico: da consulta, una por una, a todos sus pacientes.
 * Como un hilo atiende a un solo paciente a la vez, el médico solo da una consulta a la vez.
 * Cada médico tiene su propio hilo, así que varios médicos consultan al mismo tiempo.
 *
 * @author Grupo 7
 * @version 3.0
 */
class TareaConsultas implements Runnable {

    private SimulacionHospitalaria simulacion;
    private Medico medico;
    private Random aleatorio;

    /**
     * @param simulacion simulación a la que pertenece la tarea
     * @param medico médico que dará las consultas
     */
    TareaConsultas(SimulacionHospitalaria simulacion, Medico medico) {
        this.simulacion = simulacion;
        this.medico = medico;
        this.aleatorio = new Random();
    }

    /** Cuerpo del hilo: consulta de cada paciente (inicio, espera simulada y fin). */
    @Override
    public void run() {
        Object candado = this.simulacion.getCandado();
        ArrayList<Paciente> pacientes = this.medico.getListaPacientes();
        for (int i = 0; i < pacientes.size(); i++) {
            Paciente p = pacientes.get(i);
            if (this.simulacion.hayError()) {
                return;
            }
            try {
                synchronized (candado) {
                    if (!this.medico.darConsulta(p)) {
                        this.simulacion.registrarError("No se pudo iniciar la consulta de "
                                + p.getNombreCompleto() + " con " + this.medico.getNombre());
                        return;
                    }
                    this.simulacion.registrarEvento("INICIO DE CONSULTA     | " + this.simulacion.describir(p));
                }
                Thread.sleep(300 + this.aleatorio.nextInt(500));
                synchronized (candado) {
                    this.medico.finalizarConsulta(p);
                    this.simulacion.registrarEvento("FIN DE CONSULTA        | " + this.simulacion.describir(p));
                    candado.notifyAll();
                }
            } catch (InterruptedException e) {
                this.simulacion.registrarError("Interrupción durante las consultas del médico "
                        + this.medico.getNombre());
                return;
            }
        }
    }
}
