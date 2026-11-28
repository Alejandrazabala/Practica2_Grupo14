import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.stream.Stream;

// Pruebas de GestorFicheros.escribirInforme con el escenario del enunciado (cifras del ejemplo
// del apartado 5) y con periodos sin actividad. Para que no dependan de los espacios, se comparan
// las frases con los espacios repetidos reducidos a uno. Al final se muestra el informe por pantalla.

void main() throws Exception {
    int total = 0;
    int fallos = 0;

    Path dir = Files.createTempDirectory("informe_pruebas");
    Clinica clinica = null;
    String texto = "";
    String plano = "";

    // Prueba 1
    total++;
    IO.println("Prueba 1: la cabecera lleva el nombre de la clínica y el periodo");
    try {
        clinica = EscenarioDePrueba.conActividad();
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), dir.resolve("semana.txt"));
        texto = Files.readString(dir.resolve("semana.txt"));
        plano = texto.replaceAll(" +", " ");
        if (plano.contains("INFORME DE ACTIVIDAD - Clínica Veterinaria") && plano.contains("Periodo: 19/10/2026 a 25/10/2026")) {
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
    IO.println("Prueba 2: resumen: 3 citas atendidas, 1 no presentada y 1 cancelada");
    try {
        clinica = EscenarioDePrueba.conActividad();
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), dir.resolve("semana.txt"));
        texto = Files.readString(dir.resolve("semana.txt"));
        plano = texto.replaceAll(" +", " ");
        if (plano.contains("Citas atendidas 3") && plano.contains("No presentados 1") && plano.contains("Canceladas 1")) {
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
    IO.println("Prueba 3: resumen: la tasa de no presentados es 25,0 % (las cancelaciones no cuentan)");
    try {
        clinica = EscenarioDePrueba.conActividad();
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), dir.resolve("semana.txt"));
        texto = Files.readString(dir.resolve("semana.txt"));
        plano = texto.replaceAll(" +", " ");
        if (plano.contains("Tasa de no presentados 25,0 %")) {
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
    IO.println("Prueba 4: resumen: tiempo atendido 3 h 15 min");
    try {
        clinica = EscenarioDePrueba.conActividad();
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), dir.resolve("semana.txt"));
        texto = Files.readString(dir.resolve("semana.txt"));
        plano = texto.replaceAll(" +", " ");
        if (plano.contains("Tiempo atendido 3 h 15 min")) {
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
    IO.println("Prueba 5: resumen: ingresos 292,00 €");
    try {
        clinica = EscenarioDePrueba.conActividad();
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), dir.resolve("semana.txt"));
        texto = Files.readString(dir.resolve("semana.txt"));
        plano = texto.replaceAll(" +", " ");
        if (plano.contains("INGRESOS 292,00 €")) {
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
    IO.println("Prueba 6: veterinario V1: 1 atendida, 0 h 30 min, 0,8 % de ocupación y 35,00 €");
    try {
        clinica = EscenarioDePrueba.conActividad();
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), dir.resolve("semana.txt"));
        texto = Files.readString(dir.resolve("semana.txt"));
        plano = texto.replaceAll(" +", " ");
        if (plano.contains("V1 Laura Martín 1 0 h 30 min 0,8 % 35,00 €")) {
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
    IO.println("Prueba 7: veterinario V2: 1 atendida, 2 h 00 min, 3,0 % de ocupación y 222,00 €");
    try {
        clinica = EscenarioDePrueba.conActividad();
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), dir.resolve("semana.txt"));
        texto = Files.readString(dir.resolve("semana.txt"));
        plano = texto.replaceAll(" +", " ");
        if (plano.contains("V2 Pablo Ortega 1 2 h 00 min 3,0 % 222,00 €")) {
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
    IO.println("Prueba 8: veterinario V3: 1 atendida, 0 h 45 min, 1,1 % de ocupación y 35,00 €");
    try {
        clinica = EscenarioDePrueba.conActividad();
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), dir.resolve("semana.txt"));
        texto = Files.readString(dir.resolve("semana.txt"));
        plano = texto.replaceAll(" +", " ");
        if (plano.contains("V3 Elena Sanz 1 0 h 45 min 1,1 % 35,00 €")) {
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
    IO.println("Prueba 9: periodo sin actividad");
    try {
        clinica = EscenarioDePrueba.clinicaBase();
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), dir.resolve("vacio.txt"));
        texto = Files.readString(dir.resolve("vacio.txt"));
        plano = texto.replaceAll(" +", " ");
        if (plano.contains("Citas atendidas 0")
                && plano.contains("No presentados 0")
                && plano.contains("Canceladas 0")
                && plano.contains("Tasa de no presentados 0,0 %")
                && plano.contains("INGRESOS 0,00 €")
                && plano.contains("Ninguna")) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
        }
    } catch (Exception e) {
        IO.println("  FALLO: excepción inesperada: " + e);
        fallos++;
    }

    // Se imprime el informe de la semana del enunciado para compararlo a simple vista
    clinica = EscenarioDePrueba.conActividad();
    GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), dir.resolve("final.txt"));
    IO.println("");
    IO.println("--- Informe de la semana del 19 al 25 de octubre ---");
    IO.println(Files.readString(dir.resolve("final.txt")));
    try (Stream<Path> arbol = Files.walk(dir)) {
        arbol.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
    }

    IO.println("");
    IO.println("RESULTADO: " + (total - fallos) + " de " + total + " pruebas correctas");
    if (fallos == 0) {
        IO.println("Todo correcto.");
    } else {
        IO.println("Hay " + fallos + " prueba(s) que fallan.");
    }
}