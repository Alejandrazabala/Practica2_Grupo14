import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// Pruebas de Clinica.atender, noPresentado y cancelar (los desenlaces), con sus importes y sus
// errores. Una cita "ya ha empezado" si su hora de inicio es igual o anterior a "ahora".
// La cita de partida es una consulta de Toby el lunes 19/10/2026 a las 9:00.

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

    LocalDateTime lunes0859 = LocalDateTime.of(2026, 10, 19, 8, 59);
    LocalDateTime lunes0900 = LocalDateTime.of(2026, 10, 19, 9, 0);
    LocalDateTime lunes0930 = LocalDateTime.of(2026, 10, 19, 9, 30);
    LocalDateTime martes1200 = LocalDateTime.of(2026, 10, 20, 12, 0);
    CitaVeterinaria devuelta = null;

    // Prueba 1
    total++;
    IO.println("Prueba 1: atender una cita que ya ha empezado la devuelve atendida, con sus notas y su importe");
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
        devuelta = clinica.atender("V1", "M001", lunes, "Esguince leve, reposo", lunes0930);
        if (devuelta == cita && devuelta.getResultado() == Resultado.ATENDIDA && devuelta.getNotas().equals("Esguince leve, reposo") && devuelta.ingreso() == 3500) {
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
    IO.println("Prueba 2: atender quita la cita de la agenda y la añade al historial");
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
        clinica.atender("V1", "M001", lunes, "Sano", lunes0930);
        if (v1.getAgenda().getNumCitas() == 0 && clinica.getHistorial().size() == 1 && clinica.getHistorial().get(0) == cita) {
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
    IO.println("Prueba 3: atender justo a la hora de inicio es válido (límite)");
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
        clinica.atender("V1", "M001", lunes, "", lunes0900);
        if (clinica.getHistorial().size() == 1) {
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
    IO.println("Prueba 4: atender no distingue mayúsculas en el código ni en el identificador");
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
        clinica.atender("v1", "m001", lunes, "Sano", lunes0930);
        if (clinica.getHistorial().size() == 1) {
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
    IO.println("Prueba 5: atender una cirugía devuelve el importe de la cirugía (222,00 euros)");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        v1 = clinica.buscarVeterinario("V1");
        v2 = clinica.buscarVeterinario("V2");
        v3 = clinica.buscarVeterinario("V3");
        toby = clinica.buscarMascota("M001");
        misi = clinica.buscarMascota("M002");
        kiwi = clinica.buscarMascota("M003");
        luna = clinica.buscarMascota("M004");

        cita = new Cirugia(toby, v2, martes, LocalTime.of(9, 0), 120, "extirpación de un quiste");
        clinica.programar(cita, ahora);
        devuelta = clinica.atender("V2", "M001", martes, "Sin complicaciones", martes1200);
        if (devuelta.ingreso() == 22200) {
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
    IO.println("Prueba 6: atender antes de que empiece lanza excepción y la clínica no cambia");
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
        try {
            clinica.atender("V1", "M001", lunes, "Sano", lunes0859);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v1.getAgenda().getNumCitas() == 1 && clinica.getHistorial().size() == 0 && cita.getResultado() == null) {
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
    IO.println("Prueba 7: atender una cita que no existe lanza excepción");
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
        try {
            clinica.atender("V1", "M001", martes, "Sano", martes1200);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v1.getAgenda().getNumCitas() == 1 && clinica.getHistorial().size() == 0) {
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
    IO.println("Prueba 8: atender con un veterinario que no existe lanza excepción");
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
        try {
            clinica.atender("V9", "M001", lunes, "Sano", lunes0930);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (e.getMessage().contains("No existe el veterinario") && clinica.getHistorial().size() == 0) {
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
    IO.println("Prueba 9: atender con una mascota que no existe lanza excepción");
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
        try {
            clinica.atender("V1", "M999", lunes, "Sano", lunes0930);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (e.getMessage().contains("No existe la mascota") && clinica.getHistorial().size() == 0) {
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
    IO.println("Prueba 10: atender dos veces la misma cita lanza excepción (la segunda vez ya no está pendiente)");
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
        devuelta = clinica.atender("V1", "M001", lunes, "Sano", lunes0930);
        try {
            clinica.atender("V1", "M001", lunes, "Sano", lunes0930);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (clinica.getHistorial().size() == 1) {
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

    // Prueba 11
    total++;
    IO.println("Prueba 11: atender con notas nulas lanza excepción y la cita sigue pendiente");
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
        try {
            clinica.atender("V1", "M001", lunes, null, lunes0930);
            IO.println("  FALLO: debía lanzar ArgumentoException");
            fallos++;
        } catch (ArgumentoException e) {
            if (cita.getResultado() == null && v1.getAgenda().getNumCitas() == 1 && clinica.getHistorial().size() == 0) {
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
    IO.println("Prueba 12: marcar como no presentada una cita que ya ha empezado: no se cobra y pasa al historial");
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
        devuelta = clinica.noPresentado("V1", "M001", lunes, lunes0930);
        if (devuelta.getResultado() == Resultado.NO_PRESENTADO && devuelta.ingreso() == 0 && v1.getAgenda().getNumCitas() == 0 && clinica.getHistorial().size() == 1) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 13
    total++;
    IO.println("Prueba 13: marcar como no presentada antes de que empiece lanza excepción y la clínica no cambia");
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
        try {
            clinica.noPresentado("V1", "M001", lunes, lunes0859);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v1.getAgenda().getNumCitas() == 1 && clinica.getHistorial().size() == 0) {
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

    // Prueba 14
    total++;
    IO.println("Prueba 14: marcar como no presentada una cita que no existe lanza excepción");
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
        try {
            clinica.noPresentado("V1", "M002", lunes, lunes0930);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            IO.println("  OK");
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 15
    total++;
    IO.println("Prueba 15: cancelar una cita que no ha empezado: no se cobra y pasa al historial");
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
        devuelta = clinica.cancelar("V1", "M001", lunes, lunes0859);
        if (devuelta.getResultado() == Resultado.CANCELADA && devuelta.ingreso() == 0 && v1.getAgenda().getNumCitas() == 0 && clinica.getHistorial().size() == 1) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 16
    total++;
    IO.println("Prueba 16: cancelar una cita que ya ha empezado lanza excepción y la clínica no cambia (límite: justo a la hora)");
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
        try {
            clinica.cancelar("V1", "M001", lunes, lunes0900);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            if (v1.getAgenda().getNumCitas() == 1 && clinica.getHistorial().size() == 0 && e.getMessage().contains("ya ha empezado")) {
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

    // Prueba 17
    total++;
    IO.println("Prueba 17: cancelar una cita que no existe lanza excepción");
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
        try {
            clinica.cancelar("V1", "M004", lunes, lunes0859);
            IO.println("  FALLO: debía lanzar ClinicaException");
            fallos++;
        } catch (ClinicaException e) {
            IO.println("  OK");
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 18
    total++;
    IO.println("Prueba 18: cancelar libera el hueco: se puede programar otra cita a la misma hora");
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
        clinica.cancelar("V1", "M001", lunes, lunes0859);
        cita = new Consulta(misi, v1, lunes, LocalTime.of(9, 0), "vómitos");
        clinica.programar(cita, ahora);
        if (v1.getAgenda().getNumCitas() == 1 && v1.getAgenda().getCitaDe("M002", lunes) == cita) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Prueba 19
    total++;
    IO.println("Prueba 19: terminar con argumentos nulos lanza excepción");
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
        try {
            clinica.cancelar(null, "M001", lunes, lunes0859);
            IO.println("  FALLO: debía lanzar ArgumentoException");
            fallos++;
        } catch (ArgumentoException e) {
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

    IO.println("");
    IO.println("RESULTADO: " + (total - fallos) + " de " + total + " pruebas correctas");
    if (fallos == 0) {
        IO.println("Todo correcto.");
    } else {
        IO.println("Hay " + fallos + " prueba(s) que fallan.");
    }
}
