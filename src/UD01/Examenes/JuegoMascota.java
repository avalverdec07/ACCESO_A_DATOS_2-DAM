package UD01.Examenes;

package mascotavirtual;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Scanner;

/**
 * Clase principal que gestiona la persistencia de la mascota en fichero binario
 * y la interacción con el usuario a través de un menú por consola.
 */
public class JuegoMascota {

    // Ruta del fichero de guardado declarada como constante
    private static final String ARCHIVO_DATOS = "mascota.sav";

    public static void main(String[] args) {
        // try-with-resources cierra automáticamente el Scanner al terminar el programa
        try (Scanner sc = new Scanner(System.in)) {

            // 1. Al arrancar, comprobamos si existe una partida guardada
            Mascota mascota = iniciarPartida(sc);

            // 2. Ejecutamos el bucle del menú sobre esa única instancia en memoria
            ejecutarMenu(mascota, sc);
        }
    }

    /**
     * Comprueba si el fichero de datos existe y contiene información.
     * Si existe y se lee correctamente, recupera la mascota guardada;
     * en caso contrario, solicita un nombre y crea una mascota nueva.
     *
     * @param sc Scanner para leer por teclado si hay que crear una mascota nueva.
     * @return Instancia de Mascota lista para jugar.
     */
    private static Mascota iniciarPartida(Scanner sc) {
        File fichero = new File(ARCHIVO_DATOS);
        Mascota mascota = null;

        // Verificamos que el archivo exista, sea un fichero regular y no esté vacío
        if (fichero.exists() && fichero.isFile() && fichero.length() > 0) {
            System.out.println("Partida encontrada. Cargando datos de " + ARCHIVO_DATOS + "...");
            mascota = cargarMascota(fichero);
            if (mascota != null) {
                System.out.println("¡Bienvenido de nuevo, " + mascota.getNombre() + "!");
            }
        }

        // Si el fichero no existía o estaba corrupto, creamos una mascota nueva
        if (mascota == null) {
            System.out.println("No hay ninguna partida válida guardada. Vamos a crear una nueva mascota.");
            String nombre = leerTextoNoVacio(sc, "Introduce el nombre de tu mascota: ");
            mascota = new Mascota(nombre);
            System.out.println("¡Has creado a " + mascota.getNombre() + "!");
        }

        return mascota;
    }

    /**
     * Deserializa el objeto Mascota desde el fichero en una única operación de lectura.
     *
     * @param fichero Referencia al archivo mascota.sav.
     * @return El objeto Mascota recuperado, o null si ocurrió un error.
     */
    private static Mascota cargarMascota(File fichero) {
        // Encadenamos ObjectInputStream sobre FileInputStream dentro de try-with-resources
        // para asegurar el cierre de los flujos aunque se produzca una excepción
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero))) {
            // Leemos el objeto completo de una sola vez y hacemos el casting a Mascota
            return (Mascota) ois.readObject();
        } catch (IOException e) {
            System.err.println("Error de entrada/salida al leer el fichero: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("Error: no se encontró la clase Mascota al deserializar: " + e.getMessage());
        } catch (ClassCastException e) {
            System.err.println("Error: el contenido del fichero no corresponde a una Mascota: " + e.getMessage());
        }
        return null;
    }

    /**
     * Serializa el objeto Mascota completo (incluidas sus enfermedades)
     * en una única operación de escritura.
     *
     * @param mascota Objeto Mascota que se desea guardar.
     * @return true si se guardó correctamente; false si hubo un error.
     */
    private static boolean guardarMascota(Mascota mascota) {
        // try-with-resources garantiza el volcado (flush) y cierre automático del flujo
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_DATOS))) {
            oos.writeObject(mascota);
            return true;
        } catch (IOException e) {
            System.err.println("Error al guardar la partida en " + ARCHIVO_DATOS + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Controla el flujo principal del menú hasta que el usuario elige la opción 6.
     *
     * @param mascota Mascota activa en memoria.
     * @param sc      Scanner para leer las opciones del usuario.
     */
    private static void ejecutarMenu(Mascota mascota, Scanner sc) {
        int opcion;

        do {
            mostrarMenu();
            opcion = leerEntero(sc, "Elige una opción (1-6): ");

            switch (opcion) {
                case 1:
                    System.out.println(mascota);
                    break;

                case 2:
                    mascota.jugar();
                    System.out.println(mascota.getNombre() + " ha jugado. "
                            + "Energía: " + mascota.getEnergia()
                            + ", Hambre: " + mascota.getHambre());
                    break;

                case 3:
                    mascota.comer();
                    System.out.println(mascota.getNombre() + " ha comido. "
                            + "Energía: " + mascota.getEnergia()
                            + ", Hambre: " + mascota.getHambre());
                    break;

                case 4:
                    mascota.dormir();
                    System.out.println(mascota.getNombre() + " ha dormido y recuperado toda su energía ("
                            + mascota.getEnergia() + ").");
                    break;

                case 5:
                    String dolencia = leerTextoNoVacio(sc, "Introduce el nombre de la enfermedad: ");
                    mascota.enfermar(dolencia);
                    System.out.println("Se ha registrado '" + dolencia + "' en el historial de "
                            + mascota.getNombre() + ".");
                    break;

                case 6:
                    // Guardamos el estado actual y confirmamos solo si la escritura tuvo éxito
                    if (guardarMascota(mascota)) {
                        System.out.println("Partida guardada correctamente en " + ARCHIVO_DATOS + ".");
                    } else {
                        System.err.println("No se pudo guardar la partida antes de salir.");
                    }
                    System.out.println("¡Hasta pronto!");
                    break;

                default:
                    System.out.println("Opción no válida. Por favor, introduce un número del 1 al 6.");
                    break;
            }

        } while (opcion != 6);
    }

    /**
     * Muestra por consola las opciones disponibles del menú.
     */
    private static void mostrarMenu() {
        System.out.println("\n--- MENÚ MI MASCOTA VIRTUAL ---");
        System.out.println("1. Ver estado de la mascota");
        System.out.println("2. Jugar");
        System.out.println("3. Dar de comer");
        System.out.println("4. Dormir");
        System.out.println("5. Llevar al veterinario (Añadir enfermedad)");
        System.out.println("6. Guardar y salir");
    }

    /**
     * Lee un número entero de forma segura usando un bucle iterativo.
     * Leer la línea completa y convertirla con Integer.parseInt evita
     * los problemas habituales de salto de línea de sc.nextInt().
     *
     * @param sc      Scanner de entrada.
     * @param mensaje Texto que se muestra al usuario.
     * @return Número entero válido introducido por el usuario.
     */
    private static int leerEntero(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.err.println("Entrada no válida. Debes escribir un número entero.");
            }
        }
    }

    /**
     * Solicita un texto al usuario hasta que introduzca una cadena no vacía.
     *
     * @param sc      Scanner de entrada.
     * @param mensaje Texto que se muestra al usuario.
     * @return Cadena de texto sin espacios sobrantes al principio ni al final.
     */
    private static String leerTextoNoVacio(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = sc.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.err.println("El texto no puede estar vacío. Inténtalo de nuevo.");
        }
    }
}
