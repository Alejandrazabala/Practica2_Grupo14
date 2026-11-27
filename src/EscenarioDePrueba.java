import java.time.LocalDate;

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
}