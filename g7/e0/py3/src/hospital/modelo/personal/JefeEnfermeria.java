package hospital.modelo.personal;

import hospital.modelo.pacientes.Paciente;
import hospital.modelo.pacientes.PacienteGeneral;
import java.util.ArrayList;

/**
 * Jefe de enfermería. Cuida pacientes generales (máximo 3, como todo enfermero)
 * y además supervisa a un equipo de enfermeros.
 *
 * @author Grupo 7
 * @version 3.0
 */
public class JefeEnfermeria extends Enfermero {

    private String areaCoordinacion;
    private ArrayList<Enfermero> equipo;

    /**
     * Crea un jefe de enfermería. Su especialidad siempre es "General".
     *
     * @param nombre nombre del jefe
     * @param cedula cédula profesional
     * @param areaCoordinacion área que coordina
     */
    public JefeEnfermeria(String nombre, String cedula, String areaCoordinacion) {
        super(nombre, cedula, "General");
        this.areaCoordinacion = textoValido(areaCoordinacion, "área de coordinación");
        this.equipo = new ArrayList<Enfermero>();
    }

    /** @return área que coordina */
    public String getAreaCoordinacion() {
        return this.areaCoordinacion;
    }

    /** @return cantidad de enfermeros en su equipo */
    public int getNoEquipo() {
        return this.equipo.size();
    }

    /**
     * Agrega un enfermero al equipo supervisado.
     *
     * @param e enfermero a supervisar
     * @return true si se agregó
     */
    public boolean agregarAEquipo(Enfermero e) {
        if (e == null) {
            System.out.println("Error: el enfermero no existe.");
            return false;
        }
        if (e == this) {
            System.out.println("Error: el jefe no puede supervisarse a sí mismo.");
            return false;
        }
        if (this.equipo.indexOf(e) != -1) {
            System.out.println("Error: " + e.getNombre() + " ya está en el equipo de " + this.getNombre() + ".");
            return false;
        }
        this.equipo.add(e);
        System.out.println(e.getNombre() + " fue agregado al equipo de " + this.getNombre() + ".");
        return true;
    }

    /**
     * Arma el reporte de supervisión: la carga de pacientes de cada enfermero del equipo.
     *
     * @return una línea de texto por cada renglón del reporte
     */
    public ArrayList<String> generarReporteSupervision() {
        ArrayList<String> lineas = new ArrayList<String>();
        lineas.add("Supervisión del equipo de " + this.getNombre() + " (área: " + this.areaCoordinacion + "):");
        if (this.equipo.size() == 0) {
            lineas.add("  (el equipo está vacío)");
            return lineas;
        }
        for (int i = 0; i < this.equipo.size(); i++) {
            Enfermero e = this.equipo.get(i);
            String aviso = "";
            if (e.getNoPacientes() >= Enfermero.LIMITE_PACIENTES) {
                aviso = "  <- CARGA COMPLETA";
            }
            lineas.add("  " + (i + 1) + ". " + e.getNombre() + " (" + e.getTipo() + ") - pacientes: "
                    + e.getNoPacientes() + "/" + Enfermero.LIMITE_PACIENTES + aviso);
        }
        return lineas;
    }

    /** Comportamiento propio: supervisa la carga de pacientes de cada enfermero del equipo. */
    public void supervisarEquipo() {
        ArrayList<String> lineas = this.generarReporteSupervision();
        System.out.println();
        for (int i = 0; i < lineas.size(); i++) {
            System.out.println(lineas.get(i));
        }
    }

    /** Solo atiende pacientes generales. */
    @Override
    public boolean puedeAtender(Paciente p) {
        return p instanceof PacienteGeneral;
    }

    /** Sobrescribe darTratamiento: conserva las reglas de Enfermero y agrega su propio mensaje. */
    @Override
    public boolean darTratamiento(Paciente p) {
        boolean ok = super.darTratamiento(p);
        if (ok) {
            System.out.println("  El jefe de enfermería registra el tratamiento en el área "
                    + this.areaCoordinacion + ".");
        }
        return ok;
    }

    /** @return tipo de enfermero */
    @Override
    public String getTipo() {
        return "Jefe de enfermería";
    }
}
