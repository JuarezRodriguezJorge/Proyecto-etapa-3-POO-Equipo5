package hospital.modelo.personal;

import hospital.modelo.excepciones.EspecialidadNoCoincideException;
import hospital.modelo.excepciones.LimitePacientesException;
import hospital.modelo.interfaces.AtencionMedica;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.sistema.Sistema;
import java.util.ArrayList;
import java.util.TreeSet;

/**
 * Clase base abstracta de los médicos.
 * Guarda hasta 10 pacientes y atiende en consulta a uno solo a la vez.
 * Cada tipo de médico decide qué pacientes puede atender.
 * Sus métodos que tocan la lista o la consulta son sincronizados (synchronized).
 *
 * @author Grupo 7
 * @version 3.0
 */
public abstract class Medico implements AtencionMedica {

    /** Máximo de pacientes asignados a un médico. */
    public static final int LIMITE_PACIENTES = 10;

    private String nombre;
    private String cedula;
    private String especialidad;
    private ArrayList<Paciente> listaPacientes;
    private Paciente pacienteEnConsulta;

    /**
     * Crea un médico sin pacientes.
     *
     * @param nombre nombre del médico
     * @param cedula cédula profesional (no se puede cambiar después)
     * @param especialidad especialidad del médico
     */
    public Medico(String nombre, String cedula, String especialidad) {
        this.nombre = textoValido(nombre, "nombre");
        this.cedula = textoValido(cedula, "cédula");
        this.especialidad = textoValido(especialidad, "especialidad");
        this.listaPacientes = new ArrayList<Paciente>();
        this.pacienteEnConsulta = null;
    }

    /**
     * Valida que un texto no sea nulo ni vacío.
     *
     * @param texto texto a validar
     * @param campo nombre del campo, solo para el mensaje de error
     * @return el texto sin espacios sobrantes, o "Sin dato" si era inválido
     */
    protected static String textoValido(String texto, String campo) {
        if (texto == null || texto.trim().length() == 0) {
            System.out.println("Error: el campo " + campo + " no puede estar vacío. Se guardará \"Sin dato\".");
            return "Sin dato";
        }
        return texto.trim();
    }

    /** @return nombre del médico */
    @Override
    public String getNombre() {
        return this.nombre;
    }

    /** @return cédula profesional */
    public String getCedula() {
        return this.cedula;
    }

    /** @return especialidad del médico */
    public String getEspecialidad() {
        return this.especialidad;
    }

    /** @return cantidad de pacientes asignados */
    public synchronized int getNoPacientes() {
        return this.listaPacientes.size();
    }

    /** @return copia de la lista de pacientes asignados (la lista original no se expone) */
    public synchronized ArrayList<Paciente> getListaPacientes() {
        return new ArrayList<Paciente>(this.listaPacientes);
    }

    /** @return paciente en consulta, o null si está libre */
    public synchronized Paciente getPacienteEnConsulta() {
        return this.pacienteEnConsulta;
    }

    /**
     * Indica si este tipo de médico puede atender a un paciente.
     *
     * @param p paciente a revisar
     * @return true si puede atenderlo
     */
    public abstract boolean puedeAtender(Paciente p);

    /** @return nombre del tipo de médico */
    public abstract String getTipo();

    /** Imprime el mensaje de registro del médico. */
    public void registroEnSistema() {
        System.out.println("Médico " + this.nombre + " registrado (" + this.getTipo() + "). Especialidad: "
                + this.especialidad);
    }

    /**
     * Revisa si el paciente ya está en la lista de este médico.
     *
     * @param p paciente a buscar
     * @return true si ya está asignado
     */
    public synchronized boolean tienePaciente(Paciente p) {
        return this.listaPacientes.indexOf(p) != -1;
    }

    /**
     * Agrega un paciente a la lista si cumple todas las restricciones.
     *
     * @param p paciente a agregar
     * @return true si se agregó, false si el paciente era nulo o ya estaba asignado
     * @throws EspecialidadNoCoincideException si el médico no puede atender ese tipo de paciente
     * @throws LimitePacientesException si el médico ya tiene 10 pacientes
     */
    public synchronized boolean agregarPaciente(Paciente p)
            throws EspecialidadNoCoincideException, LimitePacientesException {
        if (p == null) {
            System.out.println("Error: el paciente no existe.");
            return false;
        }
        if (!this.puedeAtender(p)) {
            throw new EspecialidadNoCoincideException("La especialidad no coincide (" + this.getTipo() + " de "
                    + this.especialidad + "; el paciente " + p.getNombreCompleto() + " requiere "
                    + p.getEspecialidadAtencion() + ").");
        }
        if (this.tienePaciente(p)) {
            System.out.println("Error: El paciente ya está asignado a este médico.");
            return false;
        }
        if (this.listaPacientes.size() >= LIMITE_PACIENTES) {
            throw new LimitePacientesException("El médico " + this.nombre + " ya tiene " + LIMITE_PACIENTES
                    + " pacientes; no se puede asignar a " + p.getNombreCompleto() + ".");
        }
        this.listaPacientes.add(p);
        System.out.println("Paciente asignado al médico " + this.nombre);
        return true;
    }

    /**
     * El médico pide al sistema que le asigne al paciente.
     *
     * @param sistema sistema del hospital
     * @param p paciente solicitado
     * @return true si al terminar el paciente está en su lista
     */
    public boolean solicitarPaciente(Sistema sistema, Paciente p) {
        System.out.println("El médico " + this.nombre + " solicita al paciente " + p.getNombre());
        if (!this.tienePaciente(p)) {
            try {
                sistema.asignarPaciente(this, p);
            } catch (EspecialidadNoCoincideException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (LimitePacientesException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        return this.tienePaciente(p);
    }

    /**
     * Da consulta a un paciente asignado, solo si el médico está libre
     * y el paciente está en espera.
     *
     * @param p paciente a atender
     * @return true si la consulta comenzó
     */
    public synchronized boolean darConsulta(Paciente p) {
        if (!this.tienePaciente(p)) {
            System.out.println("Error: el paciente " + p.getNombre() + " no está asignado al médico "
                    + this.nombre + ".");
            return false;
        }
        if (this.pacienteEnConsulta != null) {
            System.out.println("Error: el médico " + this.nombre + " ya está dando consulta a "
                    + this.pacienteEnConsulta.getNombre() + ". Solo puede atender a un paciente a la vez.");
            return false;
        }
        if (p.getEstado() != Paciente.ESPERA) {
            System.out.println("Error: el paciente " + p.getNombre() + " no está en espera (estado: "
                    + p.getEstadoTexto() + ").");
            return false;
        }
        this.pacienteEnConsulta = p;
        p.setEstado(Paciente.CONSULTA);
        System.out.println("El médico " + this.nombre + " está dando consulta a " + p.getNombre());
        return true;
    }

    /**
     * Termina la consulta del paciente que está atendiendo y lo deja listo para su tratamiento.
     *
     * @param p paciente que estaba en consulta
     * @return true si la consulta terminó
     */
    public synchronized boolean finalizarConsulta(Paciente p) {
        if (this.pacienteEnConsulta != p) {
            System.out.println("Error: el paciente " + p.getNombre() + " no está en consulta con el médico "
                    + this.nombre + ".");
            return false;
        }
        this.pacienteEnConsulta = null;
        p.setEstado(Paciente.CONSULTADO);
        System.out.println("El médico " + this.nombre + " terminó la consulta de " + p.getNombre());
        return true;
    }

    /**
     * Receta tratamiento a un paciente asignado que ya terminó su consulta.
     *
     * @param p paciente que recibe el tratamiento
     * @return true si se recetó el tratamiento
     */
    @Override
    public synchronized boolean darTratamiento(Paciente p) {
        if (!this.tienePaciente(p)) {
            System.out.println("Error: el paciente " + p.getNombre() + " no está asignado al médico "
                    + this.nombre + ".");
            return false;
        }
        if (p.getEstado() != Paciente.CONSULTADO) {
            System.out.println("Error: el paciente " + p.getNombre()
                    + " debe terminar su consulta antes de recibir tratamiento (estado: " + p.getEstadoTexto()
                    + ").");
            return false;
        }
        p.setEstado(Paciente.TRATAMIENTO);
        System.out.println("El médico " + this.nombre + " receta tratamiento a " + p.getNombre());
        return true;
    }

    /** Muestra los pacientes en orden alfabético descendente (apellidos, nombre y especialidad). */
    @Override
    public synchronized void verListaPacientes() {
        TreeSet<String> ordenadas = new TreeSet<String>();
        for (int i = 0; i < this.listaPacientes.size(); i++) {
            Paciente p = this.listaPacientes.get(i);
            ordenadas.add(p.getApellidos() + " " + p.getNombre() + " - " + p.getEspecialidadAtencion());
        }
        String[] arregloOrdenado = ordenadas.toArray(new String[0]);
        System.out.println("\nLista de pacientes de " + this.nombre + " (Orden Descendente):");
        if (arregloOrdenado.length == 0) {
            System.out.println("  (sin pacientes asignados)");
        }
        for (int i = arregloOrdenado.length - 1; i >= 0; i--) {
            System.out.println(arregloOrdenado[i]);
        }
    }
}
