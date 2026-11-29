import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Locale;

// Aplicación de la clínica veterinaria: menú de opciones por consola.
//
// - Al arrancar carga datos/clinica.dat si existe; si no existe o falla la carga,
//   muestra el motivo y crea la clínica de ejemplo (apartado 2 del enunciado).
// - La fecha y la hora actuales solo se calculan aquí (método ahora) y se pasan
//   como argumento a las operaciones que las necesitan.
// - Si el usuario escribe un dato con formato incorrecto, se le vuelve a pedir.
//   Los errores de las normas (ClinicaException) se muestran con su mensaje y se
//   vuelve al menú. La aplicación no termina por una excepción en ningún caso.

final Path DIRECTORIO = Path.of("datos");
final String NOMBRE_CLINICA = "Clínica Veterinaria";
final DateTimeFormatter ENTRADA_FECHA =
        DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);
final DateTimeFormatter ENTRADA_HORA =
        DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT);
final DateTimeFormatter SALIDA_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

Clinica clinica;

void main() {
    clinica = cargarOCrearClinica();
    boolean salir = false;
    while (!salir) {
        mostrarMenu();
        int opcion = leerEntero("Opción: ");
        try {
            switch (opcion) {
                case 1 -> verVeterinarios();
                case 2 -> verMascotas();
                case 3 -> altaMascota();
                case 4 -> verAgenda();
                case 5 -> pedirCita();
                case 6 -> cancelarCita();
                case 7 -> atenderCita();
                case 8 -> marcarNoPresentada();
                case 9 -> buscarPrimerHueco();
                case 10 -> verHistorial();
                case 11 -> informeActividad();
                case 0 -> salir = guardarYSalir();
                default -> IO.println("Opción no válida. Escriba un número del menú.");
            }
        } catch (ClinicaException | ArgumentoException e) {
            IO.println("ERROR: " + e.getMessage());
        } catch (Exception e) {
            IO.println("Ha ocurrido un error inesperado: " + e);
        }
    }
}

void mostrarMenu() {
    IO.println("");
    IO.println("===== " + clinica.getNombre().toUpperCase() + " =====");
    IO.println(" 1. Ver veterinarios");
    IO.println(" 2. Ver mascotas");
    IO.println(" 3. Dar de alta una mascota");
    IO.println(" 4. Ver la agenda de un veterinario");
    IO.println(" 5. Pedir cita");
    IO.println(" 6. Cancelar una cita");
    IO.println(" 7. Atender una cita");
    IO.println(" 8. Marcar como no presentada");
    IO.println(" 9. Buscar el primer hueco");
    IO.println("10. Ver el historial clínico");
    IO.println("11. Informe de actividad");
    IO.println(" 0. Guardar y salir");
}

// ----------------------------------------------------------------------
// Arranque y cierre: cargar y guardar los datos
// ----------------------------------------------------------------------

Clinica cargarOCrearClinica() {
    Path fichero = DIRECTORIO.resolve(GestorFicheros.FICHERO);
    if (Files.exists(fichero)) {
        try {
            Clinica cargada = GestorFicheros.cargar(NOMBRE_CLINICA, DIRECTORIO);
            IO.println("Datos cargados de " + fichero);
            return cargada;
        } catch (Exception e) {
            IO.println("No se han podido cargar los datos: " + e.getMessage());
            IO.println("Se crea la clínica de ejemplo.");
        }
    } else {
        IO.println("No hay datos guardados. Se crea la clínica de ejemplo.");
    }
    return crearClinicaInicial();
}

/** La clínica del apartado 2: tres veterinarios y cuatro mascotas. */
Clinica crearClinicaInicial() {
    try {
        Clinica nueva = new Clinica(NOMBRE_CLINICA);
        nueva.addVeterinario(new Veterinario("V1", "Laura Martín", Especialidad.GENERAL));
        nueva.addVeterinario(new Veterinario("V2", "Pablo Ortega", Especialidad.CIRUGIA));
        nueva.addVeterinario(new Veterinario("V3", "Elena Sanz", Especialidad.EXOTICOS));
        nueva.addMascota(new Mascota("M001", "Toby", "Ana García", Especie.PERRO,
                LocalDate.of(2020, 3, 15), 28000));
        nueva.addMascota(new Mascota("M002", "Misi", "Bruno López", Especie.GATO,
                LocalDate.of(2022, 6, 1), 4000));
        nueva.addMascota(new Mascota("M003", "Kiwi", "Carla Ruiz", Especie.EXOTICO,
                LocalDate.of(2024, 1, 10), 1800));
        nueva.addMascota(new Mascota("M004", "Luna", "Diego Martín", Especie.PERRO,
                LocalDate.of(2025, 2, 20), 8000));
        return nueva;
    } catch (Exception e) {
        IO.println("No se ha podido crear la clínica de ejemplo: " + e.getMessage());
        System.exit(1);
        return null;
    }
}

/** Opción 0: guarda los datos y termina. Si no se puede guardar, pregunta antes de salir. */
boolean guardarYSalir() {
    try {
        GestorFicheros.guardar(clinica, DIRECTORIO);
        IO.println("Datos guardados en " + DIRECTORIO.resolve(GestorFicheros.FICHERO) + ". ¡Hasta pronto!");
        return true;
    } catch (Exception e) {
        IO.println("No se han podido guardar los datos: " + e.getMessage());
        String respuesta = leerTexto("¿Salir sin guardar? (s/n): ");
        return respuesta.equalsIgnoreCase("s");
    }
}

// ----------------------------------------------------------------------
// Fecha y hora actuales (solo se calculan aquí)
// ----------------------------------------------------------------------

LocalDateTime ahora() {
    return LocalDateTime.now();
}

// ----------------------------------------------------------------------
// Lectura de datos del usuario: si el formato es incorrecto, se vuelve a pedir
// ----------------------------------------------------------------------

String leerTexto(String pregunta) {
    String texto = IO.readln(pregunta);
    if (texto == null) {
        IO.println("");
        IO.println("Se ha cerrado la entrada de datos. La aplicación termina.");
        System.exit(0);
    }
    return texto.trim();
}

String leerTextoNoVacio(String pregunta) {
    while (true) {
        String texto = leerTexto(pregunta);
        if (!texto.isEmpty()) {
            return texto;
        }
        IO.println("Dato incorrecto: no puede estar vacío.");
    }
}

int leerEntero(String pregunta) {
    while (true) {
        String texto = leerTexto(pregunta);
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            IO.println("Dato incorrecto: debe escribir un número entero.");
        }
    }
}

int leerEnteroPositivo(String pregunta) {
    while (true) {
        int numero = leerEntero(pregunta);
        if (numero > 0) {
            return numero;
        }
        IO.println("Dato incorrecto: debe ser mayor que 0.");
    }
}

LocalDate leerFecha(String pregunta) {
    while (true) {
        String texto = leerTexto(pregunta);
        try {
            return LocalDate.parse(texto, ENTRADA_FECHA);
        } catch (DateTimeParseException e) {
            IO.println("Fecha incorrecta: use el formato dd/mm/aaaa (por ejemplo, 19/10/2026).");
        }
    }
}

LocalTime leerHora(String pregunta) {
    while (true) {
        String texto = leerTexto(pregunta);
        try {
            return LocalTime.parse(texto, ENTRADA_HORA);
        } catch (DateTimeParseException e) {
            IO.println("Hora incorrecta: use el formato hh:mm (por ejemplo, 09:30).");
        }
    }
}

/** Muestra una lista numerada y devuelve la posición elegida (empezando en 0). */
int elegirIndice(String titulo, String[] textos) {
    IO.println(titulo);
    for (int i = 0; i < textos.length; i++) {
        IO.println("  " + (i + 1) + ". " + textos[i]);
    }
    while (true) {
        int numero = leerEntero("Elija una opción (1-" + textos.length + "): ");
        if (numero >= 1 && numero <= textos.length) {
            return numero - 1;
        }
        IO.println("Opción fuera de rango.");
    }
}

// ----------------------------------------------------------------------
// Textos y formatos
// ----------------------------------------------------------------------

String nombreEspecialidad(Especialidad e) {
    if (e == Especialidad.GENERAL) {
        return "General";
    }
    if (e == Especialidad.CIRUGIA) {
        return "Cirugía";
    }
    return "Exóticos";
}

String[] nombresEspecialidades() {
    Especialidad[] valores = Especialidad.values();
    String[] nombres = new String[valores.length];
    for (int i = 0; i < valores.length; i++) {
        nombres[i] = nombreEspecialidad(valores[i]);
    }
    return nombres;
}

/** Minutos en horas y minutos: 195 se convierte en "3 h 15 min". */
String tiempo(int minutos) {
    return (minutos / 60) + " h " + String.format("%02d", minutos % 60) + " min";
}

/** Peso en kilos: 28000 se convierte en "28 kg" y 1800 en "1,8 kg". */
String pesoKg(int gramos) {
    if (gramos % 1000 == 0) {
        return (gramos / 1000) + " kg";
    }
    return String.format(Locale.forLanguageTag("es-ES"), "%.1f kg", gramos / 1000.0);
}

String anios(int edad) {
    if (edad == 1) {
        return "1 año";
    }
    return edad + " años";
}

/** Una línea con los datos principales de una cita. */
String resumenCita(Cita c) {
    if (c instanceof CitaVeterinaria) {
        CitaVeterinaria cv = (CitaVeterinaria) c;
        return cv.getInicio() + "-" + cv.getFin() + "  " + cv.getTipo() + " de "
                + cv.getMascota().getNombre() + " (" + cv.getMascota().getId() + ") - "
                + cv.descripcion();
    }
    return c.toString();
}

Veterinario pedirVeterinario() throws ClinicaException, ArgumentoException {
    String codigo = leerTextoNoVacio("Código del veterinario: ");
    Veterinario veterinario = clinica.buscarVeterinario(codigo);
    if (veterinario == null) {
        throw new ClinicaException("No existe el veterinario " + codigo);
    }
    return veterinario;
}

Mascota pedirMascota() throws ClinicaException, ArgumentoException {
    String id = leerTextoNoVacio("Identificador de la mascota: ");
    Mascota mascota = clinica.buscarMascota(id);
    if (mascota == null) {
        throw new ClinicaException("No existe la mascota " + id);
    }
    return mascota;
}

// ----------------------------------------------------------------------
// Opción 1: ver veterinarios
// ----------------------------------------------------------------------

void verVeterinarios() {
    ArrayList<Veterinario> veterinarios = clinica.getVeterinarios();
    if (veterinarios.isEmpty()) {
        IO.println("No hay veterinarios.");
        return;
    }
    IO.println("Veterinarios:");
    for (Veterinario v : veterinarios) {
        IO.println("  " + v.getCodigo() + "  " + v.getNombre() + " - "
                + nombreEspecialidad(v.getEspecialidad()));
    }
}

// ----------------------------------------------------------------------
// Opción 2: ver mascotas
// ----------------------------------------------------------------------

void verMascotas() throws ArgumentoException {
    ArrayList<Mascota> mascotas = clinica.getMascotas();
    if (mascotas.isEmpty()) {
        IO.println("No hay mascotas.");
        return;
    }
    LocalDate hoy = ahora().toLocalDate();
    IO.println("Mascotas:");
    for (Mascota m : mascotas) {
        IO.println("  " + m.getId() + "  " + m.getNombre() + " - " + m.getEspecie() + " - "
                + anios(m.getEdad(hoy)) + " - " + pesoKg(m.getPeso()) + " - " + m.getPropietario());
    }
}

// ----------------------------------------------------------------------
// Opción 3: dar de alta una mascota
// ----------------------------------------------------------------------

void altaMascota() throws ClinicaException, ArgumentoException {
    Especie[] especies = Especie.values();
    String[] nombres = new String[especies.length];
    for (int i = 0; i < especies.length; i++) {
        nombres[i] = especies[i].getNombre();
    }
    Especie especie = especies[elegirIndice("Especie:", nombres)];
    String id = leerTextoNoVacio("Identificador (por ejemplo, M005): ");
    String nombre = leerTextoNoVacio("Nombre: ");
    String propietario = leerTextoNoVacio("Propietario: ");
    LocalDate nacimiento = leerFecha("Fecha de nacimiento (dd/mm/aaaa): ");
    int peso = leerEnteroPositivo("Peso en gramos: ");
    if (nacimiento.isAfter(ahora().toLocalDate())) {
        throw new ArgumentoException("La fecha de nacimiento no puede ser futura");
    }
    Mascota mascota = new Mascota(id, nombre, propietario, especie, nacimiento, peso);
    clinica.addMascota(mascota);
    IO.println("Mascota dada de alta: " + mascota);
}

// ----------------------------------------------------------------------
// Opción 4: ver la agenda de un veterinario
// ----------------------------------------------------------------------

void verAgenda() throws ClinicaException, ArgumentoException {
    Veterinario veterinario = pedirVeterinario();
    LocalDate fecha = leerFecha("Fecha (dd/mm/aaaa): ");
    IO.println("Agenda de " + veterinario.getNombre() + " el " + fecha.format(SALIDA_FECHA) + ":");
    if (!Clinica.abre(fecha)) {
        IO.println("  La clínica está cerrada ese día.");
        return;
    }
    ArrayList<Cita> citas = veterinario.getAgenda().getCitasDel(fecha);
    if (citas.isEmpty()) {
        IO.println("  No hay citas.");
    }
    for (Cita c : citas) {
        IO.println("  " + resumenCita(c));
    }
    IO.println("  Tiempo libre: " + tiempo(veterinario.getAgenda().getTiempoLibre(fecha)));
}

// ----------------------------------------------------------------------
// Opción 5: pedir cita
// ----------------------------------------------------------------------

void pedirCita() throws ClinicaException, ArgumentoException {
    int tipo = elegirIndice("Tipo de cita:", new String[] {"Consulta", "Cirugía"});
    Veterinario veterinario = pedirVeterinario();
    Mascota mascota = pedirMascota();
    LocalDate fecha = leerFecha("Fecha (dd/mm/aaaa): ");
    LocalTime hora = leerHora("Hora de inicio (hh:mm): ");
    CitaVeterinaria cita;
    if (tipo == 0) {
        String motivo = leerTextoNoVacio("Motivo de la consulta: ");
        cita = new Consulta(mascota, veterinario, fecha, hora, motivo);
    } else {
        int duracion = leerEnteroPositivo("Duración en minutos (de 30 a 240, de 30 en 30): ");
        String intervencion = leerTextoNoVacio("Intervención: ");
        cita = new Cirugia(mascota, veterinario, fecha, hora, duracion, intervencion);
    }
    clinica.programar(cita, ahora());
    IO.println("Cita programada el " + fecha.format(SALIDA_FECHA) + ": " + resumenCita(cita));
    IO.println("Precio: " + Clinica.euros(cita.precio()));
}

// ----------------------------------------------------------------------
// Opciones 6, 7 y 8: cancelar, atender y marcar como no presentada
// ----------------------------------------------------------------------

void cancelarCita() throws ClinicaException, ArgumentoException {
    String codigo = leerTextoNoVacio("Código del veterinario: ");
    String idMascota = leerTextoNoVacio("Identificador de la mascota: ");
    LocalDate fecha = leerFecha("Fecha de la cita (dd/mm/aaaa): ");
    CitaVeterinaria cita = clinica.cancelar(codigo, idMascota, fecha, ahora());
    IO.println("Cita cancelada: " + resumenCita(cita));
}

void atenderCita() throws ClinicaException, ArgumentoException {
    String codigo = leerTextoNoVacio("Código del veterinario: ");
    String idMascota = leerTextoNoVacio("Identificador de la mascota: ");
    LocalDate fecha = leerFecha("Fecha de la cita (dd/mm/aaaa): ");
    String notas = leerTexto("Notas (pueden estar vacías): ");
    CitaVeterinaria cita = clinica.atender(codigo, idMascota, fecha, notas, ahora());
    IO.println("Cita atendida: " + resumenCita(cita));
    IO.println("Importe: " + Clinica.euros(cita.ingreso()));
}

void marcarNoPresentada() throws ClinicaException, ArgumentoException {
    String codigo = leerTextoNoVacio("Código del veterinario: ");
    String idMascota = leerTextoNoVacio("Identificador de la mascota: ");
    LocalDate fecha = leerFecha("Fecha de la cita (dd/mm/aaaa): ");
    CitaVeterinaria cita = clinica.noPresentado(codigo, idMascota, fecha, ahora());
    IO.println("Cita marcada como no presentada (no se cobra): " + resumenCita(cita));
}

// ----------------------------------------------------------------------
// Opción 9: buscar el primer hueco
// ----------------------------------------------------------------------

void buscarPrimerHueco() throws ArgumentoException {
    Especialidad especialidad =
            Especialidad.values()[elegirIndice("Especialidad:", nombresEspecialidades())];
    LocalDate fecha = leerFecha("Fecha (dd/mm/aaaa): ");
    int duracion = leerEnteroPositivo("Duración en minutos: ");
    Veterinario veterinario = clinica.veterinarioConPrimerHueco(especialidad, fecha, duracion);
    if (veterinario == null) {
        IO.println("No hay ningún hueco de " + duracion + " minutos ese día.");
        return;
    }
    LocalTime hora = veterinario.getAgenda().primerHueco(fecha, duracion);
    IO.println("Primer hueco: " + veterinario.getNombre() + " (" + veterinario.getCodigo()
            + ") a las " + hora);
}

// ----------------------------------------------------------------------
// Opción 10: ver el historial clínico de una mascota
// ----------------------------------------------------------------------

String nombreResultado(Resultado r) {
    if (r == Resultado.ATENDIDA) {
        return "Atendida";
    }
    if (r == Resultado.NO_PRESENTADO) {
        return "No presentado";
    }
    return "Cancelada";
}

void verHistorial() throws ClinicaException, ArgumentoException {
    Mascota mascota = pedirMascota();
    IO.println("Historial clínico de " + mascota.getNombre() + " (" + mascota.getId() + "):");
    boolean hayCitas = false;
    for (CitaVeterinaria c : clinica.getHistorial()) {
        if (c.getMascota().getId().equals(mascota.getId())) {
            hayCitas = true;
            IO.println("  " + c.getFecha().format(SALIDA_FECHA) + " " + resumenCita(c));
            IO.println("      " + nombreResultado(c.getResultado()) + " - "
                    + Clinica.euros(c.ingreso()) + " - Notas: " + c.getNotas());
        }
    }
    if (!hayCitas) {
        IO.println("  Todavía no tiene citas en el historial.");
    }
}

// ----------------------------------------------------------------------
// Opción 11: informe de actividad
// ----------------------------------------------------------------------

void informeActividad() throws Exception {
    LocalDate desde = leerFecha("Desde (dd/mm/aaaa): ");
    LocalDate hasta = leerFecha("Hasta (dd/mm/aaaa): ");
    Path fichero = DIRECTORIO.resolve("informe_" + desde + "_" + hasta + ".txt");
    GestorFicheros.escribirInforme(clinica, desde, hasta, fichero);
    IO.println("Informe generado en " + fichero);
}
