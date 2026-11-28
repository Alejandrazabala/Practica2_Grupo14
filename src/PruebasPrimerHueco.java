import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// Pruebas de Clinica.veterinarioConPrimerHueco: el primer hueco entre varios veterinarios
// y un domingo. Si hay empate, gana el veterinario dado de alta primero.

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
    IO.println("Prueba 1: en una clínica sin citas, para GENERAL el primer hueco es del primer veterinario dado de alta (V1)");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        if (clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, lunes, 30) == v1) {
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
    IO.println("Prueba 2: si V1 está ocupado a las 9:00, el primer hueco para GENERAL es de V2 (un cirujano también atiende GENERAL)");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");

        cita = new Consulta(toby, v1, lunes, LocalTime.of(9, 0), "cojera");
        clinica.programar(cita, ahora);
        if (clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, lunes, 30) == v2) {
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
    IO.println("Prueba 3: si V1 y V2 están ocupados a las 9:00, el primer hueco para GENERAL es de V3");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");

        cita = new Consulta(toby, v1, lunes, LocalTime.of(9, 0), "cojera");
        clinica.programar(cita, ahora);
        cita = new Cirugia(luna, v2, lunes, LocalTime.of(9, 0), 60, "quiste");
        clinica.programar(cita, ahora);
        if (clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, lunes, 30) == v3) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 4
    total++;
    IO.println("Prueba 4: si los tres están ocupados, gana el que antes queda libre (V1 a las 9:30; V2 a las 10:00; V3 a las 9:45)");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");

        cita = new Consulta(toby, v1, lunes, LocalTime.of(9, 0), "cojera");
        clinica.programar(cita, ahora);
        cita = new Cirugia(luna, v2, lunes, LocalTime.of(9, 0), 60, "quiste");
        clinica.programar(cita, ahora);
        cita = new Consulta(kiwi, v3, lunes, LocalTime.of(9, 0), "revisión anual");
        clinica.programar(cita, ahora);
        if (clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, lunes, 30) == v1 && v1.getAgenda().primerHueco(lunes, 30).equals(LocalTime.of(9, 30))) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 5
    total++;
    IO.println("Prueba 5: si el hueco que se pide es de 45 minutos, cuenta lo que dura de verdad (V1 queda libre a las 9:30 y V3 a las 9:45)");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");

        cita = new Consulta(toby, v1, lunes, LocalTime.of(9, 0), "cojera");
        clinica.programar(cita, ahora);
        cita = new Cirugia(luna, v2, lunes, LocalTime.of(9, 0), 60, "quiste");
        clinica.programar(cita, ahora);
        cita = new Consulta(kiwi, v3, lunes, LocalTime.of(9, 0), "revisión anual");
        clinica.programar(cita, ahora);
        v1.getAgenda().reservar(new CitaDePrueba("X1", lunes, LocalTime.of(10, 0), 30));
        if (clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, lunes, 45) == v3) {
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
    IO.println("Prueba 6: para EXOTICOS solo puede ser V3");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        if (clinica.veterinarioConPrimerHueco(Especialidad.EXOTICOS, lunes, 30) == v3) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 7
    total++;
    IO.println("Prueba 7: para CIRUGIA solo puede ser V2");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        if (clinica.veterinarioConPrimerHueco(Especialidad.CIRUGIA, lunes, 30) == v2) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 8
    total++;
    IO.println("Prueba 8: si el único veterinario de la especialidad no tiene hueco, devuelve null");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");

        v3.getAgenda().reservar(new CitaDePrueba("X1", lunes, LocalTime.of(9, 0), 660));
        if (clinica.veterinarioConPrimerHueco(Especialidad.EXOTICOS, lunes, 30) == null) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 9
    total++;
    IO.println("Prueba 9: en domingo devuelve null");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        if (clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, domingo, 30) == null) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 10
    total++;
    IO.println("Prueba 10: si la duración es mayor que la jornada devuelve null");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");
        if (clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, lunes, 700) == null) {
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
    IO.println("Prueba 11: el hueco se busca solo en el día pedido: si V1 está ocupado el martes, el lunes sigue libre");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");

        cita = new Consulta(toby, v1, martes, LocalTime.of(9, 0), "cojera");
        clinica.programar(cita, ahora);
        if (clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, lunes, 30) == v1 && clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, martes, 30) == v2) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 12
    total++;
    IO.println("Prueba 12: una especialidad nula lanza excepción");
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
            clinica.veterinarioConPrimerHueco(null, lunes, 30);
            IO.println("  FALLO: debía lanzar ArgumentoException");
            fallos++;
        } catch (ArgumentoException e) {
            IO.println("  OK");
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 13
    total++;
    IO.println("Prueba 13: una fecha nula lanza excepción");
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
            clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, null, 30);
            IO.println("  FALLO: debía lanzar ArgumentoException");
            fallos++;
        } catch (ArgumentoException e) {
            IO.println("  OK");
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 14
    total++;
    IO.println("Prueba 14: una duración de 0 minutos lanza excepción");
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
            clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, lunes, 0);
            IO.println("  FALLO: debía lanzar ArgumentoException");
            fallos++;
        } catch (ArgumentoException e) {
            IO.println("  OK");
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
