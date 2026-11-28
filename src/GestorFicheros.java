import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

/**
 * Guarda y carga los datos de la clínica en un fichero (clinica.dat).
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
}