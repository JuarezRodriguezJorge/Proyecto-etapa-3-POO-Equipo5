package hospital.modelo.archivos;

import hospital.modelo.excepciones.BitacoraException;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Guarda los acontecimientos de la simulación en orden (en memoria, sin depender de la
 * ventana) y los escribe en un archivo de texto cuando se pide generar la bitácora.
 * Sus métodos son sincronizados porque varios hilos registran acontecimientos.
 *
 * @author Grupo 7
 * @version 3.0
 */
public class Bitacora {

    /** Carpeta donde se guardan los archivos de bitácora. */
    public static final String CARPETA = "test/bitacoras";

    private ArrayList<String> eventos;
    private LocalDateTime inicio;
    private LocalDateTime fin;
    private DateTimeFormatter formatoHora;
    private DateTimeFormatter formatoFecha;
    private DateTimeFormatter formatoNombre;

    /** Crea una bitácora vacía. */
    public Bitacora() {
        this.eventos = new ArrayList<String>();
        this.inicio = null;
        this.fin = null;
        this.formatoHora = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
        this.formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        this.formatoNombre = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    }

    /** Borra los acontecimientos anteriores y guarda la fecha y hora de inicio. */
    public synchronized void iniciar() {
        this.eventos.clear();
        this.inicio = LocalDateTime.now();
        this.fin = null;
    }

    /** Guarda la fecha y hora de finalización. */
    public synchronized void finalizar() {
        this.fin = LocalDateTime.now();
    }

    /**
     * Agrega un acontecimiento al final de la lista, con la hora en que ocurrió.
     *
     * @param texto descripción del acontecimiento
     * @return la línea completa que se guardó (hora + texto)
     */
    public synchronized String registrar(String texto) {
        String linea = "[" + LocalDateTime.now().format(this.formatoHora) + "] " + texto;
        this.eventos.add(linea);
        return linea;
    }

    /** @return cantidad de acontecimientos registrados */
    public synchronized int getNoEventos() {
        return this.eventos.size();
    }

    /** @return nombre del archivo, distinto para cada simulación (usa la fecha y hora de inicio) */
    public synchronized String getNombreArchivo() {
        if (this.inicio == null) {
            return "bitacora_sin_iniciar.txt";
        }
        return "bitacora_" + this.inicio.format(this.formatoNombre) + ".txt";
    }

    /**
     * Escribe el archivo .txt con la fecha y hora de inicio y fin y los acontecimientos en orden.
     * El archivo siempre se cierra, aunque ocurra un error (bloque finally).
     *
     * @return ruta del archivo generado
     * @throws BitacoraException si la simulación no tiene inicio y fin, o si falla la creación o escritura
     */
    public synchronized String generarArchivo() throws BitacoraException {
        if (this.inicio == null || this.fin == null) {
            throw new BitacoraException("La bitácora no tiene registrados el inicio y el fin de la simulación.");
        }
        File carpeta = new File(CARPETA);
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw new BitacoraException("No se pudo crear la carpeta " + CARPETA + ".");
        }
        File archivo = new File(carpeta, this.getNombreArchivo());
        BufferedWriter escritor = null;
        try {
            escritor = new BufferedWriter(new FileWriter(archivo));
            escritor.write("BITÁCORA DE LA SIMULACIÓN HOSPITALARIA");
            escritor.newLine();
            escritor.write("Inicio de la simulación: " + this.inicio.format(this.formatoFecha));
            escritor.newLine();
            escritor.write("Fin de la simulación:    " + this.fin.format(this.formatoFecha));
            escritor.newLine();
            escritor.write("Total de acontecimientos: " + this.eventos.size());
            escritor.newLine();
            escritor.newLine();
            escritor.write("ACONTECIMIENTOS (en el orden en que ocurrieron)");
            escritor.newLine();
            for (int i = 0; i < this.eventos.size(); i++) {
                escritor.write(this.eventos.get(i));
                escritor.newLine();
            }
        } catch (IOException e) {
            throw new BitacoraException("Error al crear o escribir el archivo " + archivo.getPath() + ": "
                    + e.getMessage(), e);
        } finally {
            if (escritor != null) {
                try {
                    escritor.close();
                } catch (IOException e) {
                    System.out.println("Error al cerrar el archivo de la bitácora: " + e.getMessage());
                }
            }
        }
        return archivo.getPath();
    }
}
