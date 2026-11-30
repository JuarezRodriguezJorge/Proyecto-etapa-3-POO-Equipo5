package hospital.modelo.simulacion;

import hospital.modelo.archivos.Bitacora;
import hospital.modelo.excepciones.BitacoraException;
import hospital.modelo.excepciones.EspecialidadNoCoincideException;
import hospital.modelo.excepciones.LimitePacientesException;
import hospital.modelo.excepciones.SimulacionEnEjecucionException;
import hospital.modelo.excepciones.SimulacionNoFinalizadaException;
import hospital.modelo.interfaces.ObservadorSimulacion;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.pacientes.PacienteEspecialidad;
import hospital.modelo.pacientes.PacienteGeneral;
import hospital.modelo.personal.Enfermero;
import hospital.modelo.personal.EnfermeroEspecialista;
import hospital.modelo.personal.EnfermeroGeneral;
import hospital.modelo.personal.JefeEnfermeria;
import hospital.modelo.personal.Medico;
import hospital.modelo.personal.MedicoEspecialista;
import hospital.modelo.personal.MedicoGeneral;
import hospital.modelo.sistema.Sistema;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Simulación concurrente del hospital.
 * Es un Runnable: su hilo "Coordinador" prepara los datos, arranca los hilos de los médicos
 * (uno por médico) y de los tratamientos (uno por paciente), espera a que todos terminen (join)
 * y cierra la simulación. Todos los hilos comparten un solo objeto candado para sincronizarse.
 * No usa Swing: avisa a quien lo observe mediante la interfaz ObservadorSimulacion.
 *
 * @author Grupo 7
 * @version 3.0
 */
public class SimulacionHospitalaria implements Runnable {

    /** Estado: aún no se ha iniciado ninguna simulación. */
    public static final String SIN_INICIAR = "Sin iniciar";
    /** Estado: la simulación está corriendo. */
    public static final String EN_EJECUCION = "En ejecución";
    /** Estado: la simulación terminó satisfactoriamente. */
    public static final String FINALIZADA = "Finalizada";
    /** Estado: la simulación terminó por un error. */
    public static final String FINALIZADA_CON_ERRORES = "Finalizada con errores";

    private final Object candado = new Object();
    private String estado;
    private boolean hayError;
    private Sistema sistema;
    private JefeEnfermeria jefe;
    private Bitacora bitacora;
    private ArrayList<ObservadorSimulacion> observadores;
    private ArrayList<Thread> hilos;
    private HashMap<Paciente, Medico> medicoDe;
    private HashMap<Paciente, Enfermero> enfermeroDe;
    private int rechazosEspecialidad;

    /** Crea una simulación sin iniciar. */
    public SimulacionHospitalaria() {
        this.estado = SIN_INICIAR;
        this.hayError = false;
        this.bitacora = new Bitacora();
        this.observadores = new ArrayList<ObservadorSimulacion>();
        this.hilos = new ArrayList<Thread>();
        this.medicoDe = new HashMap<Paciente, Medico>();
        this.enfermeroDe = new HashMap<Paciente, Enfermero>();
    }

    // ------------------------------------------------------------------
    // Observadores y consultas
    // ------------------------------------------------------------------

    /**
     * Registra un observador que recibirá los avisos de la simulación.
     *
     * @param observador quien quiere enterarse de los acontecimientos
     */
    public void agregarObservador(ObservadorSimulacion observador) {
        synchronized (this.candado) {
            this.observadores.add(observador);
        }
    }

    /** @return estado actual de la simulación */
    public String getEstado() {
        synchronized (this.candado) {
            return this.estado;
        }
    }

    /** @return objeto que usan todos los hilos como candado de sincronización */
    Object getCandado() {
        return this.candado;
    }

    /** @return true si algún hilo reportó un error o una interrupción */
    boolean hayError() {
        synchronized (this.candado) {
            return this.hayError;
        }
    }

    /**
     * Describe a un paciente con su médico y su enfermero, para identificarlos en cada acontecimiento.
     *
     * @param p paciente
     * @return texto "Paciente: ... | Médico: ... | Enfermero: ..."
     */
    String describir(Paciente p) {
        Medico m = this.medicoDe.get(p);
        Enfermero e = this.enfermeroDe.get(p);
        String nombreMedico = "(sin asignar)";
        String nombreEnfermero = "(sin asignar)";
        if (m != null) {
            nombreMedico = m.getNombre();
        }
        if (e != null) {
            nombreEnfermero = e.getNombre();
        }
        return "Paciente: " + p.getNombreCompleto() + " | Médico: " + nombreMedico + " | Enfermero: "
                + nombreEnfermero;
    }

    // ------------------------------------------------------------------
    // Registro de acontecimientos y avisos a los observadores
    // ------------------------------------------------------------------

    /**
     * Guarda un acontecimiento en la bitácora y avisa a los observadores.
     * Se hace dentro del candado para que el orden de la bitácora y el de la ventana sea el mismo.
     *
     * @param texto descripción del acontecimiento
     */
    void registrarEvento(String texto) {
        synchronized (this.candado) {
            String linea = this.bitacora.registrar(texto);
            for (int i = 0; i < this.observadores.size(); i++) {
                this.observadores.get(i).nuevoEvento(linea);
            }
        }
    }

    /**
     * Registra un error o una interrupción de un hilo y despierta a los hilos que esperan,
     * para que ninguno se quede esperando para siempre.
     *
     * @param detalle descripción del error
     */
    void registrarError(String detalle) {
        synchronized (this.candado) {
            this.hayError = true;
            this.registrarEvento("ERROR | " + detalle);
            this.candado.notifyAll();
        }
    }

    private void cambiarEstado(String nuevoEstado) {
        synchronized (this.candado) {
            this.estado = nuevoEstado;
            for (int i = 0; i < this.observadores.size(); i++) {
                this.observadores.get(i).cambioEstado(nuevoEstado);
            }
        }
    }

    // ------------------------------------------------------------------
    // Inicio de la simulación
    // ------------------------------------------------------------------

    /**
     * Inicia la simulación en segundo plano (el método regresa de inmediato).
     *
     * @throws SimulacionEnEjecucionException si ya hay una simulación corriendo
     */
    public void iniciar() throws SimulacionEnEjecucionException {
        synchronized (this.candado) {
            if (this.estado.equals(EN_EJECUCION)) {
                throw new SimulacionEnEjecucionException(
                        "Ya existe una simulación en ejecución. Espera a que termine para iniciar otra.");
            }
            this.hayError = false;
            this.rechazosEspecialidad = 0;
            this.medicoDe.clear();
            this.enfermeroDe.clear();
            this.bitacora.iniciar();
            this.cambiarEstado(EN_EJECUCION);
        }
        Thread coordinador = new Thread(this, "Coordinador");
        coordinador.start();
    }

    /** Cuerpo del hilo Coordinador: prepara, arranca los hilos, espera a que terminen y finaliza. */
    @Override
    public void run() {
        this.crearSistema();
        this.asignarPacientes();
        this.supervisar();
        this.crearHilos();

        this.registrarEvento("INICIO DE LA ATENCIÓN | Hilos en ejecución: " + this.hilos.size());
        for (int i = 0; i < this.hilos.size(); i++) {
            this.hilos.get(i).start();
        }
        for (int i = 0; i < this.hilos.size(); i++) {
            try {
                this.hilos.get(i).join();
            } catch (InterruptedException e) {
                this.registrarError("El coordinador fue interrumpido mientras esperaba a los hilos");
                for (int j = 0; j < this.hilos.size(); j++) {
                    this.hilos.get(j).interrupt();
                }
                break;
            }
        }
        this.finalizar();
    }

    // ------------------------------------------------------------------
    // Preparación de los datos de la simulación
    // ------------------------------------------------------------------

    private void crearSistema() {
        this.sistema = new Sistema("Hospital General POO");
        this.registrarEvento("INICIO DE LA SIMULACIÓN | " + this.sistema.getNombreHospital());

        this.sistema.registroMedico(new MedicoGeneral("Dr. Hernández", "MG-101", "Consultorio 1"));
        this.sistema.registroMedico(new MedicoGeneral("Dra. Salinas", "MG-102", "Consultorio 2"));
        this.sistema.registroMedico(new MedicoEspecialista("Dr. Vargas", "ME-201", "Cardiología", "Cert. Cardiología"));
        this.sistema.registroMedico(new MedicoEspecialista("Dra. Ortega", "ME-202", "Pediatría", "Cert. Pediatría"));

        EnfermeroGeneral e1 = new EnfermeroGeneral("Enf. Ruiz", "EG-301", "Matutino");
        EnfermeroGeneral e2 = new EnfermeroGeneral("Enf. Mora", "EG-302", "Vespertino");
        EnfermeroGeneral e3 = new EnfermeroGeneral("Enf. Pérez", "EG-303", "Nocturno");
        this.jefe = new JefeEnfermeria("Jefa Campos", "JE-401", "Urgencias");
        this.sistema.registroEnfermero(e1);
        this.sistema.registroEnfermero(e2);
        this.sistema.registroEnfermero(e3);
        this.sistema.registroEnfermero(this.jefe);
        this.sistema.registroEnfermero(new EnfermeroEspecialista("Enf. Reyes", "EE-501", "Cardiología", "Cert. Cardio"));
        this.sistema.registroEnfermero(new EnfermeroEspecialista("Enf. Luna", "EE-502", "Pediatría", "Cert. Pediatría"));
        this.jefe.agregarAEquipo(e1);
        this.jefe.agregarAEquipo(e2);
        this.jefe.agregarAEquipo(e3);

        String[] nombres = {"Ana", "Luis", "María", "Pedro", "Sofía", "Jorge", "Elena", "Raúl", "Carla", "Diego",
            "Lucía"};
        String[] apellidos = {"Torres", "Gómez", "Díaz", "Ríos", "Núñez", "Vega", "Soto", "Cruz", "Mena", "Paz",
            "Ortiz"};
        String[] motivos = {"Dolor de cabeza", "Fiebre", "Tos persistente", "Dolor de espalda", "Mareos",
            "Dolor de garganta", "Revisión general", "Dolor abdominal", "Cansancio", "Alergia", "Gripe"};
        for (int i = 0; i < nombres.length; i++) {
            this.sistema.registroPaciente(new PacienteGeneral(nombres[i], apellidos[i], motivos[i]));
        }
        this.sistema.registroPaciente(new PacienteEspecialidad("Iván", "Bravo", "Cardiología", "Arritmia"));
        this.sistema.registroPaciente(new PacienteEspecialidad("Rosa", "Lara", "Cardiología", "Hipertensión"));
        this.sistema.registroPaciente(new PacienteEspecialidad("Hugo", "Peña", "Cardiología", "Soplo cardíaco"));
        this.sistema.registroPaciente(new PacienteEspecialidad("Mía", "Rojas", "Pediatría", "Bronquitis"));
        this.sistema.registroPaciente(new PacienteEspecialidad("Leo", "Salas", "Pediatría", "Control de crecimiento"));
        this.sistema.registroPaciente(new PacienteEspecialidad("Nora", "Ibarra", "Pediatría", "Otitis"));

        this.registrarEvento("REGISTRO | Médicos: " + this.sistema.getNoMedicos() + " | Enfermeros: "
                + this.sistema.getNoEnfermeros() + " | Pacientes: " + this.sistema.getNoPacientes());
    }

    /**
     * Asigna a cada paciente un médico y un enfermero probando uno por uno.
     * Las excepciones de especialidad y de límite se capturan aquí y la simulación continúa.
     */
    private void asignarPacientes() {
        ArrayList<Paciente> pacientes = this.sistema.getListaPacientes();
        for (int i = 0; i < pacientes.size(); i++) {
            Paciente p = pacientes.get(i);
            Medico m = this.asignarMedico(p);
            Enfermero e = this.asignarEnfermero(p);
            if (m == null || e == null) {
                this.registrarError("No se pudo asignar médico y enfermero al paciente " + p.getNombreCompleto());
            } else {
                this.medicoDe.put(p, m);
                this.enfermeroDe.put(p, e);
                this.registrarEvento("ASIGNACIÓN              | " + this.describir(p));
            }
        }
        this.registrarEvento("ASIGNACIONES RECHAZADAS POR ESPECIALIDAD (EspecialidadNoCoincideException atendidas): "
                + this.rechazosEspecialidad);
    }

    private Medico asignarMedico(Paciente p) {
        ArrayList<Medico> medicos = this.sistema.getListaMedicos();
        for (int i = 0; i < medicos.size(); i++) {
            Medico m = medicos.get(i);
            try {
                this.sistema.asignarPaciente(m, p);
                return m;
            } catch (EspecialidadNoCoincideException e) {
                this.rechazosEspecialidad++;
            } catch (LimitePacientesException e) {
                this.registrarEvento("ASIGNACIÓN RECHAZADA    | " + e.getMessage());
            }
        }
        return null;
    }

    private Enfermero asignarEnfermero(Paciente p) {
        ArrayList<Enfermero> enfermeros = this.sistema.getListaEnfermeros();
        for (int i = 0; i < enfermeros.size(); i++) {
            Enfermero e = enfermeros.get(i);
            try {
                this.sistema.asignarPaciente(e, p);
                return e;
            } catch (EspecialidadNoCoincideException ex) {
                this.rechazosEspecialidad++;
            } catch (LimitePacientesException ex) {
                this.registrarEvento("ASIGNACIÓN RECHAZADA    | " + ex.getMessage());
            }
        }
        return null;
    }

    /** El jefe de enfermería supervisa la carga de su equipo antes de iniciar la atención. */
    private void supervisar() {
        ArrayList<String> lineas = this.jefe.generarReporteSupervision();
        for (int i = 0; i < lineas.size(); i++) {
            this.registrarEvento("SUPERVISIÓN             | " + lineas.get(i).trim());
        }
    }

    /** Crea un hilo por cada médico con pacientes y un hilo por cada tratamiento. */
    private void crearHilos() {
        this.hilos.clear();
        ArrayList<Medico> medicos = this.sistema.getListaMedicos();
        for (int i = 0; i < medicos.size(); i++) {
            Medico m = medicos.get(i);
            if (m.getNoPacientes() > 0) {
                this.hilos.add(new Thread(new TareaConsultas(this, m), "Consultas-" + m.getNombre()));
            }
        }
        ArrayList<Enfermero> enfermeros = this.sistema.getListaEnfermeros();
        for (int i = 0; i < enfermeros.size(); i++) {
            Enfermero e = enfermeros.get(i);
            ArrayList<Paciente> lista = e.getListaPacientes();
            for (int j = 0; j < lista.size(); j++) {
                Paciente p = lista.get(j);
                this.hilos.add(new Thread(new TareaTratamiento(this, e, p),
                        "Tratamiento-" + e.getNombre() + "-" + p.getNombre()));
            }
        }
    }

    // ------------------------------------------------------------------
    // Fin de la simulación y bitácora
    // ------------------------------------------------------------------

    private boolean todosAtendidos() {
        ArrayList<Paciente> pacientes = this.sistema.getListaPacientes();
        for (int i = 0; i < pacientes.size(); i++) {
            if (pacientes.get(i).getEstado() != Paciente.ATENDIDO) {
                return false;
            }
        }
        return true;
    }

    /** Cierra la simulación: resumen, fecha de fin, estado final y aviso a los observadores. */
    private void finalizar() {
        synchronized (this.candado) {
            boolean exitosa = !this.hayError && this.todosAtendidos();
            ArrayList<Paciente> pacientes = this.sistema.getListaPacientes();
            int atendidos = 0;
            for (int i = 0; i < pacientes.size(); i++) {
                if (pacientes.get(i).getEstado() == Paciente.ATENDIDO) {
                    atendidos++;
                }
            }
            this.registrarEvento("RESUMEN | Pacientes atendidos: " + atendidos + " de " + pacientes.size());
            for (int i = 0; i < pacientes.size(); i++) {
                Paciente p = pacientes.get(i);
                this.registrarEvento("RESUMEN | " + this.describir(p) + " | " + p.getTipo() + " | Estado: "
                        + p.getEstadoTexto());
            }
            if (exitosa) {
                this.registrarEvento("FIN DE LA SIMULACIÓN | Todos los pacientes concluyeron su atención");
            } else {
                this.registrarEvento("FIN DE LA SIMULACIÓN CON ERRORES | Hay pacientes sin atender");
            }
            this.bitacora.finalizar();
            if (exitosa) {
                this.cambiarEstado(FINALIZADA);
            } else {
                this.cambiarEstado(FINALIZADA_CON_ERRORES);
            }
            for (int i = 0; i < this.observadores.size(); i++) {
                this.observadores.get(i).simulacionFinalizada(exitosa);
            }
        }
    }

    /**
     * Genera el archivo de bitácora de la simulación que acaba de terminar.
     *
     * @return ruta del archivo generado
     * @throws SimulacionNoFinalizadaException si la simulación no terminó satisfactoriamente
     * @throws BitacoraException si falla la creación o escritura del archivo
     */
    public String generarBitacora() throws SimulacionNoFinalizadaException, BitacoraException {
        synchronized (this.candado) {
            if (!this.estado.equals(FINALIZADA)) {
                throw new SimulacionNoFinalizadaException(
                        "No se puede generar la bitácora: la simulación no ha finalizado satisfactoriamente (estado: "
                        + this.estado + ").");
            }
        }
        return this.bitacora.generarArchivo();
    }
}
