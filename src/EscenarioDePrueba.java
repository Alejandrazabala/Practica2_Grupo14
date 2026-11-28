import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Datos de ejemplo para las pruebas: los veterinarios y las mascotas del
 * apartado 2 del enunciado y, con actividad, el escenario del apartado 7.
 */
class EscenarioDePrueba {

    /** Clínica con los 3 veterinarios y las 4 mascotas de ejemplo, sin citas. */
    static Clinica clinicaBase() throws Exception {
        Clinica clinica = new Clinica("Clínica Veterinaria");
        clinica.addVeterinario(new Veterinario("V1", "Laura Martín", Especialidad.GENERAL));
        clinica.addVeterinario(new Veterinario("V2", "Pablo Ortega", Especialidad.CIRUGIA));
        clinica.addVeterinario(new Veterinario("V3", "Elena Sanz", Especialidad.EXOTICOS));
        clinica.addMascota(new Mascota("M001", "Toby", "Ana García", Especie.PERRO,
                LocalDate.of(2020, 3, 15), 28000));
        clinica.addMascota(new Mascota("M002", "Misi", "Bruno López", Especie.GATO,
                LocalDate.of(2022, 6, 1), 4000));
        clinica.addMascota(new Mascota("M003", "Kiwi", "Carla Ruiz", Especie.EXOTICO,
                LocalDate.of(2024, 1, 10), 1800));
        clinica.addMascota(new Mascota("M004", "Luna", "Diego Martín", Especie.PERRO,
                LocalDate.of(2025, 2, 20), 8000));
        return clinica;
    }

    /**
     * El escenario del apartado 7 del enunciado. Con la fecha actual fija del
     * viernes 16/10/2026 a las 10:00 se programan 5 citas; el miércoles 21/10 a
     * las 9:00 se cancela la cita 5; el viernes 23/10 a las 9:00 se atienden las
     * citas 1 a 3 y se marca la 4 como no presentada.
     */
    static Clinica conActividad() throws Exception {
        Clinica clinica = clinicaBase();
        Veterinario v1 = clinica.buscarVeterinario("V1");
        Veterinario v2 = clinica.buscarVeterinario("V2");
        Veterinario v3 = clinica.buscarVeterinario("V3");
        Mascota toby = clinica.buscarMascota("M001");
        Mascota misi = clinica.buscarMascota("M002");
        Mascota kiwi = clinica.buscarMascota("M003");
        Mascota luna = clinica.buscarMascota("M004");

        LocalDateTime viernes16 = LocalDateTime.of(2026, 10, 16, 10, 0);
        clinica.programar(new Consulta(toby, v1, LocalDate.of(2026, 10, 19),
                LocalTime.of(9, 0), "cojera"), viernes16);
        clinica.programar(new Consulta(kiwi, v3, LocalDate.of(2026, 10, 19),
                LocalTime.of(10, 0), "revisión anual"), viernes16);
        clinica.programar(new Cirugia(toby, v2, LocalDate.of(2026, 10, 20),
                LocalTime.of(9, 0), 120, "extirpación de un quiste"), viernes16);
        clinica.programar(new Consulta(luna, v1, LocalDate.of(2026, 10, 21),
                LocalTime.of(11, 0), "vómitos"), viernes16);
        clinica.programar(new Consulta(misi, v1, LocalDate.of(2026, 10, 22),
                LocalTime.of(12, 0), "pérdida de apetito"), viernes16);

        LocalDateTime miercoles21 = LocalDateTime.of(2026, 10, 21, 9, 0);
        clinica.cancelar("V1", "M002", LocalDate.of(2026, 10, 22), miercoles21);

        LocalDateTime viernes23 = LocalDateTime.of(2026, 10, 23, 9, 0);
        clinica.atender("V1", "M001", LocalDate.of(2026, 10, 19), "Esguince leve, reposo", viernes23);
        clinica.atender("V3", "M003", LocalDate.of(2026, 10, 19), "Sano", viernes23);
        clinica.atender("V2", "M001", LocalDate.of(2026, 10, 20), "Sin complicaciones", viernes23);
        clinica.noPresentado("V1", "M004", LocalDate.of(2026, 10, 21), viernes23);
        return clinica;
    }
}