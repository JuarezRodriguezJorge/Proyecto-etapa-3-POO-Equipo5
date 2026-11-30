package hospital.modelo.personal;

import hospital.modelo.excepciones.EspecialidadNoCoincideException;
import hospital.modelo.excepciones.LimitePacientesException;
import hospital.modelo.interfaces.AtencionMedica;
import hospital.modelo.pacientes.Paciente;
import java.util.ArrayList;
import java.util.TreeSet;

/**
 * Clase base abstracta de los enfermeros.
 * Cuida hasta 3 pacientes. Cada tipo de enfermero decide qué pacientes puede atender.
 * Sus métodos que tocan la lista de pacientes son sincronizados (synchronized).
 *
 * @author Grupo 7
 * @version 3.0
 */
public abstract class Enfermero implements AtencionMedica {

    /** Máximo de pacientes asignados a un enfermero. */
    public static final int LIMITE_PACIENTES = 3;

    private String nombre;
    private String cedula;
    private String especialidad;
    private ArrayList<Paciente> listaPacientes;

    /**
     * Crea un enfermero sin pacientes.
     *
     * @param nombre nombre del enfermero
     * @param cedula cédula profesional (no se puede cambiar después)
     * @param especialidad especialidad del enfermero
     */
    public Enfermero(String nombre, String cedula, String especialidad) {
        this.nombre = textoValido(nombre, "nombre");
        this.cedula = textoValido(cedula, "cédula");
        this.especialidad = textoValido(especialidad, "especialidad");
        this.listaPacientes = new ArrayList<Paciente>();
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

    /** @return nombre del enfermero */
    @Override
    public String getNombre() {
        return this.nombre;
    }

    /** @return cédula profesional */
    public String getCedula() {
        return this.cedula;
    }

    /** @return especialidad del enfermero */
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

    /**
     * Indica si este tipo de enfermero puede atender a un paciente.
     *
     * @param p paciente a revisar
     * @return true si puede atenderlo
     */
    public abstract boolean puedeAtender(Paciente p);

    /** @return nombre del tipo de enfermero */
    public abstract String getTipo();

    /** Imprime el mensaje de registro del enfermero. */
    public void registroEnSistema() {
        System.out.println("Enfermero " + this.nombre + " registrado (" + this.getTipo() + "). Especialidad: "
                + this.especialidad);
    }

    /**
     * Revisa si el paciente ya está en la lista de este enfermero.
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
     * @throws EspecialidadNoCoincideException si el enfermero no puede atender ese tipo de paciente
     * @throws LimitePacientesException si el enfermero ya tiene 3 pacientes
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
            System.out.println("Error: El paciente ya está asignado a este enfermero.");
            return false;
        }
        if (this.listaPacientes.size() >= LIMITE_PACIENTES) {
            throw new LimitePacientesException("El enfermero " + this.nombre + " ya tiene " + LIMITE_PACIENTES
                    + " pacientes; no se puede asignar a " + p.getNombreCompleto() + ".");
        }
        this.listaPacientes.add(p);
        System.out.println("Paciente asignado al enfermero " + this.nombre);
        return true;
    }

    /**
     * Aplica el tratamiento a un paciente asignado que ya terminó su consulta.
     *
     * @param p paciente que recibe el tratamiento
     * @return true si se aplicó el tratamiento
     */
    @Override
    public synchronized boolean darTratamiento(Paciente p) {
        if (!this.tienePaciente(p)) {
            System.out.println("Error: el paciente " + p.getNombre() + " no está asignado al enfermero "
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
        System.out.println("El enfermero " + this.nombre + " aplica el tratamiento a " + p.getNombre());
        return true;
    }

    /**
     * Termina el tratamiento de un paciente y lo marca como atendido.
     *
     * @param p paciente que estaba en tratamiento
     * @return true si el tratamiento terminó
     */
    public synchronized boolean finalizarTratamiento(Paciente p) {
        if (!this.tienePaciente(p) || p.getEstado() != Paciente.TRATAMIENTO) {
            System.out.println("Error: el paciente " + p.getNombre() + " no está en tratamiento con el enfermero "
                    + this.nombre + ".");
            return false;
        }
        p.setEstado(Paciente.ATENDIDO);
        System.out.println("El enfermero " + this.nombre + " terminó el tratamiento de " + p.getNombre());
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
