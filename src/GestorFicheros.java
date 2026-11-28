import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Guarda y carga los datos de la clínica en un fichero (clinica.dat)
 * y escribe el informe de actividad en un fichero de texto.
 *
 * Los datos se guardan con un único flujo (ObjectOutputStream) en este orden:
 * la lista de veterinarios (cada uno con su agenda y sus citas pendientes), la
 * lista de mascotas y el historial. Con un único flujo se conservan las
 * referencias compartidas: las citas, pendientes o del historial, apuntan a los
 * mismos objetos Mascota y Veterinario que las listas.
 */
public class GestorFicheros {

    public static final String FICHERO = "clinica.dat";

    private GestorFicheros() {
    }

    /**
     * Guarda la clínica en el fichero clinica.dat del directorio (se crea si no existe).
     *
     * @throws ArgumentoException si algún argumento es null
     * @throws IOException        si hay un error de entrada/salida
     */
    public static void guardar(Clinica clinica, Path directorio)
            throws ArgumentoException, IOException {
        if (clinica == null || directorio == null) {
            throw new ArgumentoException("La clínica y el directorio no pueden ser nulos");
        }
        Files.createDirectories(directorio);
        try (ObjectOutputStream salida =
                     new ObjectOutputStream(Files.newOutputStream(directorio.resolve(FICHERO)))) {
            salida.writeObject(clinica.getVeterinarios());
            salida.writeObject(clinica.getMascotas());
            salida.writeObject(clinica.getHistorial());
        }
    }

    /**
     * Carga la clínica del fichero clinica.dat del directorio y la reconstruye con
     * addVeterinario, addMascota y addHistorial.
     *
     * @param nombre nombre de la clínica (el nombre no se guarda en el fichero)
     * @throws ClinicaException   si el fichero no contiene una clínica (por ejemplo,
     *                            porque lo guardó otra versión del programa)
     * @throws ArgumentoException si algún argumento es null
     * @throws IOException        si hay un error de entrada/salida
     */
    public static Clinica cargar(String nombre, Path directorio)
            throws ArgumentoException, ClinicaException, IOException {
        if (nombre == null || directorio == null) {
            throw new ArgumentoException("El nombre y el directorio no pueden ser nulos");
        }
        Object veterinarios;
        Object mascotas;
        Object historial;
        try (ObjectInputStream entrada =
                     new ObjectInputStream(Files.newInputStream(directorio.resolve(FICHERO)))) {
            veterinarios = entrada.readObject();
            if (!(veterinarios instanceof ArrayList)) {
                throw new ClinicaException("El fichero no contiene una lista de veterinarios");
            }
            mascotas = entrada.readObject();
            if (!(mascotas instanceof ArrayList)) {
                throw new ClinicaException("El fichero no contiene una lista de mascotas");
            }
            historial = entrada.readObject();
            if (!(historial instanceof ArrayList)) {
                throw new ClinicaException("El fichero no contiene un historial de citas");
            }
        } catch (ClassNotFoundException e) {
            throw new ClinicaException("El fichero no contiene una clínica: " + e.getMessage());
        }

        Clinica clinica = new Clinica(nombre);
        for (Object o : (ArrayList<?>) veterinarios) {
            if (!(o instanceof Veterinario)) {
                throw new ClinicaException("El fichero no contiene una lista de veterinarios");
            }
            clinica.addVeterinario((Veterinario) o);
        }
        for (Object o : (ArrayList<?>) mascotas) {
            if (!(o instanceof Mascota)) {
                throw new ClinicaException("El fichero no contiene una lista de mascotas");
            }
            clinica.addMascota((Mascota) o);
        }
        for (Object o : (ArrayList<?>) historial) {
            if (!(o instanceof CitaVeterinaria)) {
                throw new ClinicaException("El fichero no contiene un historial de citas");
            }
            clinica.addHistorial((CitaVeterinaria) o);
        }
        return clinica;
    }

    // ------------------------------------------------------------------
    // Informe de actividad
    // ------------------------------------------------------------------

    private static final int ANCHO = 72;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale ESPANOL = Locale.forLanguageTag("es-ES");

    /**
     * Escribe en un fichero de texto las estadísticas de la actividad entre dos
     * fechas (ambas incluidas), calculadas con las citas de clinica.historialEntre.
     *
     * @throws ArgumentoException si algún argumento es null o desde es posterior a hasta
     * @throws IOException        si hay un error de entrada/salida
     */
    public static void escribirInforme(Clinica clinica, LocalDate desde, LocalDate hasta,
                                       Path fichero) throws ArgumentoException, IOException {
        if (clinica == null || fichero == null) {
            throw new ArgumentoException("La clínica y el fichero no pueden ser nulos");
        }
        ArrayList<CitaVeterinaria> periodo = clinica.historialEntre(desde, hasta);

        // ---- Resumen ----
        int atendidas = 0;
        int noPresentados = 0;
        int canceladas = 0;
        int minutosAtendidos = 0;
        int ingresos = 0;
        for (CitaVeterinaria c : periodo) {
            if (c.getResultado() == Resultado.ATENDIDA) {
                atendidas++;
                minutosAtendidos += c.getDuracion();
                ingresos += c.ingreso();
            } else if (c.getResultado() == Resultado.NO_PRESENTADO) {
                noPresentados++;
            } else if (c.getResultado() == Resultado.CANCELADA) {
                canceladas++;
            }
        }
        // Las cancelaciones no cuentan porque se avisaron a tiempo
        double tasa = 0;
        if (atendidas + noPresentados > 0) {
            tasa = 100.0 * noPresentados / (atendidas + noPresentados);
        }

        // ---- Días de apertura del periodo y minutos de la jornada ----
        int diasApertura = 0;
        for (LocalDate dia = desde; !dia.isAfter(hasta); dia = dia.plusDays(1)) {
            if (Clinica.abre(dia)) {
                diasApertura++;
            }
        }
        int minutosJornada = (int) Duration.between(Clinica.APERTURA, Clinica.CIERRE).toMinutes();

        StringBuilder sb = new StringBuilder();
        linea(sb, "=".repeat(ANCHO));
        linea(sb, "INFORME DE ACTIVIDAD - " + clinica.getNombre());
        linea(sb, "Periodo: " + desde.format(FORMATO_FECHA) + " a " + hasta.format(FORMATO_FECHA));
        linea(sb, "=".repeat(ANCHO));
        linea(sb, "");

        linea(sb, "RESUMEN");
        linea(sb, resumen("Citas atendidas", String.valueOf(atendidas)));
        linea(sb, resumen("No presentados", String.valueOf(noPresentados)));
        linea(sb, resumen("Canceladas", String.valueOf(canceladas)));
        linea(sb, resumen("Tasa de no presentados", porcentaje(tasa)));
        linea(sb, resumen("Tiempo atendido", tiempo(minutosAtendidos)));
        linea(sb, resumen("INGRESOS", Clinica.euros(ingresos)));
        linea(sb, "");

        // ---- Actividad por veterinario ----
        linea(sb, "ACTIVIDAD POR VETERINARIO");
        linea(sb, String.format("  %-5s%-20s%10s%13s%11s%11s",
                "Cód.", "Nombre", "Atendidas", "Tiempo", "Ocupación", "Ingresos"));
        for (Veterinario v : clinica.getVeterinarios()) {
            int atendidasVet = 0;
            int minutosVet = 0;
            int ingresosVet = 0;
            for (CitaVeterinaria c : periodo) {
                if (c.getResultado() == Resultado.ATENDIDA
                        && c.getVeterinario().getCodigo().equals(v.getCodigo())) {
                    atendidasVet++;
                    minutosVet += c.getDuracion();
                    ingresosVet += c.ingreso();
                }
            }
            double ocupacion = 0;
            if (diasApertura > 0) {
                ocupacion = 100.0 * minutosVet / ((double) diasApertura * minutosJornada);
            }
            linea(sb, String.format("  %-5s%-20s%10d%13s%11s%11s", v.getCodigo(), v.getNombre(),
                    atendidasVet, tiempo(minutosVet), porcentaje(ocupacion),
                    Clinica.euros(ingresosVet)));
        }
        linea(sb, "");

        // ---- Citas atendidas por tipo ----
        int consultas = 0;
        int ingresosConsultas = 0;
        int cirugias = 0;
        int ingresosCirugias = 0;
        for (CitaVeterinaria c : periodo) {
            if (c.getResultado() == Resultado.ATENDIDA) {
                if (c.getTipo().equals("Consulta")) {
                    consultas++;
                    ingresosConsultas += c.ingreso();
                } else if (c.getTipo().equals("Cirugía")) {
                    cirugias++;
                    ingresosCirugias += c.ingreso();
                }
            }
        }
        linea(sb, "CITAS ATENDIDAS POR TIPO");
        linea(sb, String.format("  %-12s%-5d%10s", "Consulta", consultas, Clinica.euros(ingresosConsultas)));
        linea(sb, String.format("  %-12s%-5d%10s", "Cirugía", cirugias, Clinica.euros(ingresosCirugias)));
        linea(sb, "");

        // ---- Citas atendidas por especie ----
        linea(sb, "CITAS ATENDIDAS POR ESPECIE");
        for (Especie especie : Especie.values()) {
            int n = 0;
            for (CitaVeterinaria c : periodo) {
                if (c.getResultado() == Resultado.ATENDIDA
                        && c.getMascota().getEspecie() == especie) {
                    n++;
                }
            }
            linea(sb, String.format("  %-12s%d", especie.getNombre(), n));
        }
        linea(sb, "");

        // ---- Mascota con más citas atendidas (si hay empate, la primera dada de alta) ----
        Mascota mejorMascota = null;
        int mejorNumero = 0;
        for (Mascota m : clinica.getMascotas()) {
            int n = 0;
            for (CitaVeterinaria c : periodo) {
                if (c.getResultado() == Resultado.ATENDIDA
                        && c.getMascota().getId().equals(m.getId())) {
                    n++;
                }
            }
            if (n > mejorNumero) {
                mejorMascota = m;
                mejorNumero = n;
            }
        }
        linea(sb, "MASCOTA CON MÁS CITAS ATENDIDAS");
        if (mejorMascota == null) {
            linea(sb, "  Ninguna");
        } else if (mejorNumero == 1) {
            linea(sb, "  " + mejorMascota + ": 1 cita");
        } else {
            linea(sb, "  " + mejorMascota + ": " + mejorNumero + " citas");
        }

        Path carpeta = fichero.toAbsolutePath().getParent();
        if (carpeta != null) {
            Files.createDirectories(carpeta);
        }
        Files.writeString(fichero, sb.toString());
    }

    private static void linea(StringBuilder sb, String texto) {
        sb.append(texto).append(System.lineSeparator());
    }

    /** Línea del resumen: la etiqueta a la izquierda y el valor alineado a la derecha. */
    private static String resumen(String etiqueta, String valor) {
        return String.format("  %-28s%18s", etiqueta, valor);
    }

    /** Un porcentaje con un decimal y coma decimal: "25,0 %". */
    private static String porcentaje(double valor) {
        return String.format(ESPANOL, "%.1f %%", valor);
    }

    /** Minutos en horas y minutos: 195 se convierte en "3 h 15 min". */
    private static String tiempo(int minutos) {
        return (minutos / 60) + " h " + String.format("%02d", minutos % 60) + " min";
    }
}