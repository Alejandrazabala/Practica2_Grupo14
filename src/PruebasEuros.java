// Pruebas de Clinica.euros: formato de los importes (céntimos a euros con coma decimal).

void main() throws Exception {
    int total = 0;
    int fallos = 0;



    // Prueba 1
    total++;
    IO.println("Prueba 1: euros(1250) da \"12,50 €\"");
    try {
        if (Clinica.euros(1250).equals("12,50 €")) {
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
    IO.println("Prueba 2: euros(3500) da \"35,00 €\"");
    try {
        if (Clinica.euros(3500).equals("35,00 €")) {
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
    IO.println("Prueba 3: euros(22200) da \"222,00 €\"");
    try {
        if (Clinica.euros(22200).equals("222,00 €")) {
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
    IO.println("Prueba 4: euros(29200) da \"292,00 €\"");
    try {
        if (Clinica.euros(29200).equals("292,00 €")) {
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
    IO.println("Prueba 5: euros(0) da \"0,00 €\"");
    try {
        if (Clinica.euros(0).equals("0,00 €")) {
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
    IO.println("Prueba 6: euros(5) da \"0,05 €\"");
    try {
        if (Clinica.euros(5).equals("0,05 €")) {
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
    IO.println("Prueba 7: euros(100) da \"1,00 €\"");
    try {
        if (Clinica.euros(100).equals("1,00 €")) {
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
    IO.println("Prueba 8: euros(99) da \"0,99 €\"");
    try {
        if (Clinica.euros(99).equals("0,99 €")) {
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
    IO.println("Prueba 9: euros(123456) da \"1234,56 €\"");
    try {
        if (Clinica.euros(123456).equals("1234,56 €")) {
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
    IO.println("Prueba 10: euros(-250) da \"-2,50 €\"");
    try {
        if (Clinica.euros(-250).equals("-2,50 €")) {
            IO.println("  OK");
        } else {
            IO.println("  FALLO");
            fallos++;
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
