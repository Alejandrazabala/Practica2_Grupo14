import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * Clínica veterinaria. Guarda los veterinarios (cada uno con su agenda), las
 * mascotas de los clientes y el historial de citas terminadas (atendidas, no
 * presentadas y canceladas).
 *
 * La clínica aplica las normas del enunciado (apartado 2) antes de delegar en
 * la agenda de cada veterinario. La fecha y la hora actuales no se leen del
 * ordenador: se reciben como argumento (ahora), para que las pruebas no
 * dependan del día en que se ejecutan.
 */
public class Clinica {

    public static final LocalTime APERTURA = LocalTime.of(9, 0);
    public static final LocalTime CIERRE = LocalTime.of(20, 0);

    private final String nombre;
    private final ArrayList<Veterinario> veterinarios;
    private final ArrayList<Mascota> mascotas;
    private final ArrayList<CitaVeterinaria> historial;

    /**
     * @throws ArgumentoException si el nombre es nulo o está vacío
     */
    public Clinica(String nombre) throws ArgumentoException {
        if (nombre == null || nombre.isBlank()) {
            throw new ArgumentoException("El nombre de la clínica no puede ser nulo ni vacío");
        }
        this.nombre = nombre;
        this.veterinarios = new ArrayList<>();
        this.mascotas = new ArrayList<>();
        this.historial = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    /** La clínica abre de lunes a sábado y cierra los domingos. */
    public static boolean abre(LocalDate fecha) {
        return fecha != null && fecha.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    // ------------------------------------------------------------------
    // Veterinarios, mascotas e historial
    // ------------------------------------------------------------------

    /**
     * @throws ClinicaException  si ya existe un veterinario con ese código
     * @throws ArgumentoException si el veterinario es null
     */
    public void addVeterinario(Veterinario v) throws ClinicaException, ArgumentoException {
        if (v == null) {
            throw new ArgumentoException("El veterinario no puede ser nulo");
        }
        if (buscarVeterinario(v.getCodigo()) != null) {
            throw new ClinicaException("Ya existe un veterinario con el código " + v.getCodigo());
        }
        veterinarios.add(v);
    }

    /**
     * @throws ClinicaException  si ya existe una mascota con ese identificador
     * @throws ArgumentoException si la mascota es null
     */
    public void addMascota(Mascota m) throws ClinicaException, ArgumentoException {
        if (m == null) {
            throw new ArgumentoException("La mascota no puede ser nula");
        }
        if (buscarMascota(m.getId()) != null) {
            throw new ClinicaException("Ya existe una mascota con el identificador " + m.getId());
        }
        mascotas.add(m);
    }

    /**
     * Añade al historial una cita ya terminada, sin comprobar nada más. Se usa
     * para cargar los datos y para preparar escenarios de prueba.
     */
    public void addHistorial(CitaVeterinaria c) throws ArgumentoException {
        if (c == null) {
            throw new ArgumentoException("La cita no puede ser nula");
        }
        historial.add(c);
    }

    /** Devuelve el veterinario con ese código (sin distinguir mayúsculas) o null. */
    public Veterinario buscarVeterinario(String codigo) throws ArgumentoException {
        if (codigo == null) {
            throw new ArgumentoException("El código del veterinario no puede ser nulo");
        }
        for (Veterinario v : veterinarios) {
            if (v.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return v;
            }
        }
        return null;
    }

    /** Devuelve la mascota con ese identificador (sin distinguir mayúsculas) o null. */
    public Mascota buscarMascota(String id) throws ArgumentoException {
        if (id == null) {
            throw new ArgumentoException("El identificador de la mascota no puede ser nulo");
        }
        for (Mascota m : mascotas) {
            if (m.getId().equalsIgnoreCase(id.trim())) {
                return m;
            }
        }
        return null;
    }

    /** Copia de la lista de veterinarios (los objetos son los mismos). */
    public ArrayList<Veterinario> getVeterinarios() {
        return new ArrayList<>(veterinarios);
    }

    /** Copia de la lista de mascotas (los objetos son los mismos). */
    public ArrayList<Mascota> getMascotas() {
        return new ArrayList<>(mascotas);
    }

    /** Copia del historial de citas terminadas. */
    public ArrayList<CitaVeterinaria> getHistorial() {
        return new ArrayList<>(historial);
    }

    // ------------------------------------------------------------------
    // Formato de importes
    // ------------------------------------------------------------------

    /** Da formato a un importe en céntimos: 1250 se convierte en "12,50 €". */
    public static String euros(int centimos) {
        String signo = "";
        if (centimos < 0) {
            signo = "-";
        }
        long absoluto = Math.abs((long) centimos);
        return signo + (absoluto / 100) + "," + String.format("%02d", absoluto % 100) + " €";
    }

    // ------------------------------------------------------------------
    // Programar citas
    // ------------------------------------------------------------------

    /**
     * Programa una cita: comprueba que el veterinario y la mascota son de la
     * clínica, comprueba las normas y reserva en la agenda del veterinario.
     * Si algo falla, la clínica no cambia.
     *
     * @param ahora fecha y hora actuales
     * @throws ClinicaException   si la cita incumple alguna norma o no cabe en la agenda
     * @throws ArgumentoException si algún argumento es null
     */
    public void programar(CitaVeterinaria cita, LocalDateTime ahora)
            throws ClinicaException, ArgumentoException {
        if (cita == null || ahora == null) {
            throw new ArgumentoException("La cita y la fecha y hora actuales no pueden ser nulas");
        }
        Veterinario veterinario = cita.getVeterinario();
        if (buscarVeterinario(veterinario.getCodigo()) != veterinario) {
            throw new ClinicaException("El veterinario " + veterinario.getCodigo()
                    + " no pertenece a la clínica");
        }
        Mascota mascota = cita.getMascota();
        if (buscarMascota(mascota.getId()) != mascota) {
            throw new ClinicaException("La mascota " + mascota.getId()
                    + " no está dada de alta en la clínica");
        }
        cita.comprobarNormas(ahora);
        try {
            veterinario.getAgenda().reservar(cita);
        } catch (ArgumentoException e) {
            // La agenda rechaza citas que se solapan o clientes repetidos
            throw new ClinicaException(e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Terminar citas: atender, no presentado y cancelar
    // ------------------------------------------------------------------

    /**
     * Atiende una cita que ya ha empezado: la quita de la agenda, la termina
     * como ATENDIDA con las notas (pueden estar vacías), la añade al historial
     * y la devuelve.
     *
     * @throws ClinicaException si no existe la cita o todavía no ha empezado
     */
    public CitaVeterinaria atender(String codigoVet, String idMascota, LocalDate fecha,
                                   String notas, LocalDateTime ahora) throws ClinicaException, ArgumentoException {
        return terminarCita(codigoVet, idMascota, fecha, ahora, Resultado.ATENDIDA, notas);
    }

    /**
     * Marca como no presentada una cita que ya ha empezado: no se cobra, pero
     * cuenta en las estadísticas.
     *
     * @throws ClinicaException si no existe la cita o todavía no ha empezado
     */
    public CitaVeterinaria noPresentado(String codigoVet, String idMascota, LocalDate fecha,
                                        LocalDateTime ahora) throws ClinicaException, ArgumentoException {
        return terminarCita(codigoVet, idMascota, fecha, ahora, Resultado.NO_PRESENTADO, "");
    }

    /**
     * Cancela una cita que todavía no ha empezado.
     *
     * @throws ClinicaException si no existe la cita o ya ha empezado
     */
    public CitaVeterinaria cancelar(String codigoVet, String idMascota, LocalDate fecha,
                                    LocalDateTime ahora) throws ClinicaException, ArgumentoException {
        return terminarCita(codigoVet, idMascota, fecha, ahora, Resultado.CANCELADA, "");
    }

    /**
     * Busca la cita pendiente de esa mascota con ese veterinario ese día, la
     * quita de la agenda, la termina con el resultado, la añade al historial y
     * la devuelve. Todas las comprobaciones se hacen antes de cambiar nada.
     */
    private CitaVeterinaria terminarCita(String codigoVet, String idMascota, LocalDate fecha,
                                         LocalDateTime ahora, Resultado resultado, String notas)
            throws ClinicaException, ArgumentoException {
        if (codigoVet == null || idMascota == null || fecha == null || ahora == null
                || notas == null) {
            throw new ArgumentoException("Los argumentos no pueden ser nulos");
        }
        Veterinario veterinario = buscarVeterinario(codigoVet);
        if (veterinario == null) {
            throw new ClinicaException("No existe el veterinario " + codigoVet);
        }
        Mascota mascota = buscarMascota(idMascota);
        if (mascota == null) {
            throw new ClinicaException("No existe la mascota " + idMascota);
        }
        Agenda agenda = veterinario.getAgenda();
        if (!agenda.tieneCita(mascota.getId(), fecha)) {
            throw new ClinicaException("El veterinario " + veterinario.getNombre()
                    + " no tiene ninguna cita pendiente de " + mascota.getNombre()
                    + " el " + fecha);
        }
        Cita pendiente = agenda.getCitaDe(mascota.getId(), fecha);
        if (!(pendiente instanceof CitaVeterinaria)) {
            throw new ClinicaException("La cita encontrada no es una cita veterinaria");
        }
        CitaVeterinaria cita = (CitaVeterinaria) pendiente;

        boolean haEmpezado = !LocalDateTime.of(fecha, cita.getInicio()).isAfter(ahora);
        if (resultado == Resultado.CANCELADA && haEmpezado) {
            throw new ClinicaException("Una cita que ya ha empezado no se puede cancelar");
        }
        if (resultado != Resultado.CANCELADA && !haEmpezado) {
            throw new ClinicaException("La cita todavía no ha empezado: solo se puede "
                    + "atender o marcar como no presentada una cita que ya ha empezado");
        }

        agenda.cancelar(mascota.getId(), fecha); // la quita de la agenda
        cita.terminar(resultado, notas);
        historial.add(cita);
        return cita;
    }

    // ------------------------------------------------------------------
    // Primer hueco
    // ------------------------------------------------------------------

    /**
     * Veterinario que puede atender la especialidad y tiene el hueco más
     * temprano ese día para la duración indicada. Si hay empate, el que se dio
     * de alta primero. Devuelve null si ninguno tiene hueco o es domingo.
     */
    public Veterinario veterinarioConPrimerHueco(Especialidad e, LocalDate fecha, int duracion)
            throws ArgumentoException {
        if (e == null || fecha == null) {
            throw new ArgumentoException("La especialidad y la fecha no pueden ser nulas");
        }
        if (duracion <= 0) {
            throw new ArgumentoException("La duración debe ser mayor que 0 minutos");
        }
        if (!abre(fecha)) {
            return null;
        }
        Veterinario mejor = null;
        LocalTime mejorHora = null;
        for (Veterinario v : veterinarios) {
            if (v.puedeAtender(e)) {
                LocalTime hora = v.getAgenda().primerHueco(fecha, duracion);
                if (hora != null && (mejorHora == null || hora.isBefore(mejorHora))) {
                    mejor = v;
                    mejorHora = hora;
                }
            }
        }
        return mejor;
    }

    // ------------------------------------------------------------------
    // Listados
    // ------------------------------------------------------------------

    /**
     * Lista nueva con las citas pendientes de todos los veterinarios entre dos
     * fechas (ambas incluidas), ordenadas por fecha y hora.
     */
    public ArrayList<CitaVeterinaria> citasEntre(LocalDate desde, LocalDate hasta)
            throws ArgumentoException {
        comprobarPeriodo(desde, hasta);
        ArrayList<CitaVeterinaria> resultado = new ArrayList<>();
        for (Veterinario v : veterinarios) {
            for (Cita c : v.getAgenda().getCitasEntre(desde, hasta)) {
                if (c instanceof CitaVeterinaria) {
                    resultado.add((CitaVeterinaria) c);
                }
            }
        }
        ordenar(resultado);
        return resultado;
    }

    /**
     * Lista nueva con las citas pendientes de una mascota en todos los
     * veterinarios, ordenadas por fecha y hora.
     */
    public ArrayList<CitaVeterinaria> citasDe(String idMascota) throws ArgumentoException {
        if (idMascota == null) {
            throw new ArgumentoException("El identificador de la mascota no puede ser nulo");
        }
        ArrayList<CitaVeterinaria> resultado = new ArrayList<>();
        for (Veterinario v : veterinarios) {
            Agenda agenda = v.getAgenda();
            for (int i = 0; i < agenda.getNumCitas(); i++) {
                Cita c = agenda.getCitaEn(i);
                if (c instanceof CitaVeterinaria && c.getCliente().equalsIgnoreCase(idMascota.trim())) {
                    resultado.add((CitaVeterinaria) c);
                }
            }
        }
        ordenar(resultado);
        return resultado;
    }

    /** Citas del historial con fecha entre las dos indicadas, ambas incluidas. */
    public ArrayList<CitaVeterinaria> historialEntre(LocalDate desde, LocalDate hasta)
            throws ArgumentoException {
        comprobarPeriodo(desde, hasta);
        ArrayList<CitaVeterinaria> resultado = new ArrayList<>();
        for (CitaVeterinaria c : historial) {
            if (!c.getFecha().isBefore(desde) && !c.getFecha().isAfter(hasta)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    private static void comprobarPeriodo(LocalDate desde, LocalDate hasta)
            throws ArgumentoException {
        if (desde == null || hasta == null) {
            throw new ArgumentoException("Las fechas no pueden ser nulas");
        }
        if (desde.isAfter(hasta)) {
            throw new ArgumentoException("La fecha inicial no puede ser posterior a la final");
        }
    }

    private static void ordenar(ArrayList<CitaVeterinaria> citas) {
        citas.sort(Comparator.comparing(CitaVeterinaria::getFecha)
                .thenComparing(CitaVeterinaria::getInicio));
    }
}