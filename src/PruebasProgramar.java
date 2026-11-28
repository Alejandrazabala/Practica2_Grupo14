import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// Pruebas de Clinica.programar (versión corta): una prueba que se cumple y otra que falla por cada
// norma del apartado 2, con los casos límite (terminar justo a las 20:00 o a las 14:00), comprobando
// que la clínica no cambia cuando falla. "Ahora" es el viernes 16/10/2026 a las 10:00.

void main() throws Exception {
    int total = 0;
    int fallos = 0;

    LocalDateTime ahora = LocalDateTime.of(2026, 10, 16, 10, 0);   // viernes 16/10/2026, 10:00
    LocalDate ayer = LocalDate.of(2026, 10, 15);
    LocalDate hoy = LocalDate.of(2026, 10, 16);
    LocalDate manana = LocalDate.of(2026, 10, 17);
    LocalDate lunes = LocalDate.of(2026, 10, 19);
    LocalDate martes = LocalDate.of(2026, 10, 20);
    LocalDate miercoles = LocalDate.of(2026, 10, 21);
    LocalDate jueves = LocalDate.of(2026, 10, 22);
    LocalDate domingo = LocalDate.of(2026, 10, 25);

    Clinica clinica = null;
    Veterinario v1 = null;
    Veterinario v2 = null;
    Veterinario v3 = null;
    Mascota toby = null;
    Mascota misi = null;
    Mascota kiwi = null;
    Mascota luna = null;
    CitaVeterinaria cita = null;

    // Prueba 1
    total++;
    IO.println("Prueba 1: una consulta correcta se programa y queda en la agenda del veterinario");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        cita = new Consulta(toby, v1, lunes, LocalTime.of(10, 0), "cojera");
        clinica.programar(cita, ahora);
        if (v1.getAgenda().getNumCitas() == 1 && v1.getAgenda().getCitaDe("M001", lunes) == cita && clinica.getHistorial().size() == 0) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 2
    total++;
    IO.println("Prueba 2: una cirugía correcta se programa");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        cita = new Cirugia(toby, v2, martes, LocalTime.of(9, 0), 120, "quiste");
        clinica.programar(cita, ahora);
        if (v2.getAgenda().getNumCitas() == 1) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 3
    total++;
    IO.println("Prueba 3: norma domingo: una cita en domingo lanza excepción y la clínica no cambia");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        try {
            cita = new Consulta(toby, v1, domingo, LocalTime.of(10, 0), "cojera");
            clinica.programar(cita, ahora);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v1.getAgenda().getNumCitas() == 0 && e.getMessage().contains("domingo")) {
                IO.println("  OK");
            } else {
                IO.println("  FALLO: " + e.getMessage());
                fallos++;
            }
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 4
    total++;
    IO.println("Prueba 4: norma horario: una cita que termina después de las 20:00 lanza excepción");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        try {
            cita = new Consulta(toby, v1, lunes, LocalTime.of(19, 45), "cojera");
            clinica.programar(cita, ahora);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v1.getAgenda().getNumCitas() == 0 && e.getMessage().contains("empezar y terminar")) {
                IO.println("  OK");
            } else {
                IO.println("  FALLO: " + e.getMessage());
                fallos++;
            }
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 5
    total++;
    IO.println("Prueba 5: norma horario: una cita que termina justo a las 20:00 es válida (límite)");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        cita = new Consulta(toby, v1, lunes, LocalTime.of(19, 30), "cojera");
        clinica.programar(cita, ahora);
        if (v1.getAgenda().getNumCitas() == 1) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 6
    total++;
    IO.println("Prueba 6: norma pasado: una cita de ayer lanza excepción y la clínica no cambia");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        try {
            cita = new Consulta(toby, v1, ayer, LocalTime.of(10, 0), "cojera");
            clinica.programar(cita, ahora);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v1.getAgenda().getNumCitas() == 0 && e.getMessage().contains("pasado")) {
                IO.println("  OK");
            } else {
                IO.println("  FALLO: " + e.getMessage());
                fallos++;
            }
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 7
    total++;
    IO.println("Prueba 7: norma especialidad: una consulta de un exótico con un generalista lanza excepción");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        try {
            cita = new Consulta(kiwi, v1, lunes, LocalTime.of(10, 0), "cojera");
            clinica.programar(cita, ahora);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v1.getAgenda().getNumCitas() == 0 && e.getMessage().contains("especialidad")) {
                IO.println("  OK");
            } else {
                IO.println("  FALLO: " + e.getMessage());
                fallos++;
            }
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 8
    total++;
    IO.println("Prueba 8: cirugía: programada para hoy lanza excepción (hay que programarla al menos el día anterior)");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        try {
            cita = new Cirugia(toby, v2, hoy, LocalTime.of(12, 0), 60, "quiste");
            clinica.programar(cita, ahora);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v2.getAgenda().getNumCitas() == 0 && e.getMessage().contains("día anterior")) {
                IO.println("  OK");
            } else {
                IO.println("  FALLO: " + e.getMessage());
                fallos++;
            }
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 9
    total++;
    IO.println("Prueba 9: cirugía: que termina a las 14:30 lanza excepción");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        try {
            cita = new Cirugia(toby, v2, martes, LocalTime.of(13, 0), 90, "quiste");
            clinica.programar(cita, ahora);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v2.getAgenda().getNumCitas() == 0 && e.getMessage().contains("14:00")) {
                IO.println("  OK");
            } else {
                IO.println("  FALLO: " + e.getMessage());
                fallos++;
            }
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 10
    total++;
    IO.println("Prueba 10: cirugía: que termina justo a las 14:00 es válida (límite)");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        cita = new Cirugia(toby, v2, martes, LocalTime.of(12, 0), 120, "quiste");
        clinica.programar(cita, ahora);
        if (v2.getAgenda().getNumCitas() == 1) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 11
    total++;
    IO.println("Prueba 11: cirugía: de 45 minutos (no es tramo de 30) lanza excepción");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        try {
            cita = new Cirugia(toby, v2, martes, LocalTime.of(9, 0), 45, "quiste");
            clinica.programar(cita, ahora);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v2.getAgenda().getNumCitas() == 0) {
                IO.println("  OK");
            } else {
                IO.println("  FALLO: " + e.getMessage());
                fallos++;
            }
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 12
    total++;
    IO.println("Prueba 12: agenda: una cita que se solapa con otra lanza excepción y la agenda no cambia");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");

        cita = new Consulta(toby, v1, lunes, LocalTime.of(10, 0), "cojera");
        clinica.programar(cita, ahora);
        try {
            cita = new Consulta(misi, v1, lunes, LocalTime.of(10, 15), "vómitos");
            clinica.programar(cita, ahora);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v1.getAgenda().getNumCitas() == 1) {
                IO.println("  OK");
            } else {
                IO.println("  FALLO: " + e.getMessage());
                fallos++;
            }
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 13
    total++;
    IO.println("Prueba 13: un veterinario que no es de la clínica lanza excepción y la clínica no cambia");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");

        v2 = new Veterinario("V9", "Ajeno", Especialidad.GENERAL);
        try {
            cita = new Consulta(toby, v2, lunes, LocalTime.of(10, 0), "cojera");
            clinica.programar(cita, ahora);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v2.getAgenda().getNumCitas() == 0 && e.getMessage().contains("no pertenece")) {
                IO.println("  OK");
            } else {
                IO.println("  FALLO: " + e.getMessage());
                fallos++;
            }
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    IO.println("");
    IO.println("RESULTADO: " + (total - fallos) + " de " + total + " pruebas correctas");
    if (fallos == 0) {
        IO.println("Todo correcto.");
    } else {
        IO.println("Hay " + fallos + " prueba(s) que fallan.");
    }
}