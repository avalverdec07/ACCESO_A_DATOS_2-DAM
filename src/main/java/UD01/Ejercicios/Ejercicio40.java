package UD01.Ejercicios;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Scanner;

/**
 * Ejercicio práctico de Acceso a Datos (2.º DAM - RA1):
 * Gestión CRUD de vehículos con persistencia en un array JSON (vehiculos.json)
 * utilizando la librería Jackson (ObjectMapper).
 *
 * NOTA:
 * Para facilitar su ejecución directa en un único archivo, la clase modelo
 * Vehiculo se declara como clase estática anidada. En un proyecto Maven
 * estructurado por paquetes, puede moverse a su propio archivo Vehiculo.java
 * sin cambiar la lógica de negocio.
 */
public class Ejercicio40 {

    // Ruta del archivo JSON donde se persiste el array de vehículos
    private static final String RUTA_ARCHIVO = "vehiculos.json";

    // Instancia reutilizable de ObjectMapper (buena práctica recomendada por Jackson)
    private static final ObjectMapper MAPPER = new ObjectMapper();

    // =========================================================================
    // CLASE MODELO (POJO / JAVABEAN)
    // =========================================================================

    /**
     * Representa un vehículo del catálogo.
     * Cumple el estándar JavaBean requerido por Jackson:
     * constructor vacío público + getters y setters públicos.
     */
    public static class Vehiculo {

        private String matricula;
        private String marca;
        private String modelo;
        private double precio;

        // Constructor vacío obligatorio para que Jackson pueda deserializar el JSON
        public Vehiculo() {
        }

        // Constructor completo para instanciar nuevos vehículos desde la aplicación
        public Vehiculo(String matricula, String marca, String modelo, double precio) {
            this.matricula = matricula;
            this.marca = marca;
            this.modelo = modelo;
            this.precio = precio;
        }

        public String getMatricula() {
            return matricula;
        }

        public void setMatricula(String matricula) {
            this.matricula = matricula;
        }

        public String getMarca() {
            return marca;
        }

        public void setMarca(String marca) {
            this.marca = marca;
        }

        public String getModelo() {
            return modelo;
        }

        public void setModelo(String modelo) {
            this.modelo = modelo;
        }

        public double getPrecio() {
            return precio;
        }

        public void setPrecio(double precio) {
            this.precio = precio;
        }

        @Override
        public String toString() {
            return String.format("%-12s | %-15s | %-18s | %10.2f €",
                    matricula, marca, modelo, precio);
        }
    }

    // =========================================================================
    // MÉTODO PRINCIPAL Y MENÚ DE CONSOLA
    // =========================================================================

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Cargamos la lista inicial desde vehiculos.json (si no existe, devuelve un ArrayList vacío)
        ArrayList<Vehiculo> vehiculos = cargarVehiculos();
        System.out.println("Sistema iniciado. Vehículos cargados desde '" + RUTA_ARCHIVO + "': " + vehiculos.size());

        int opcion = -1;

        do {
            mostrarMenu();
            opcion = leerEntero(scanner, "Elige una opción (0-6): ");

            switch (opcion) {
                case 1:
                    darDeAltaVehiculo(scanner, vehiculos);
                    break;
                case 2:
                    mostrarTodosLosVehiculos(vehiculos);
                    break;
                case 3:
                    buscarPorMarcaOModelo(scanner, vehiculos);
                    break;
                case 4:
                    modificarPrecioPorMatricula(scanner, vehiculos);
                    break;
                case 5:
                    eliminarVehiculoPorMatricula(scanner, vehiculos);
                    break;
                case 6:
                    mostrarVehiculoMayorPrecio(vehiculos);
                    break;
                case 0:
                    System.out.println("Saliendo de la aplicación. Todos los cambios están guardados en " + RUTA_ARCHIVO);
                    break;
                default:
                    System.out.println("Opción no válida. Introduce un número entre 0 y 6.");
            }
        } while (opcion != 0);

        scanner.close();
    }

    /**
     * Muestra las opciones disponibles del menú en consola.
     */
    private static void mostrarMenu() {
        System.out.println("\n==========================================");
        System.out.println("      GESTIÓN DE VEHÍCULOS (JACKSON)      ");
        System.out.println("==========================================");
        System.out.println("1. Dar de alta un vehículo");
        System.out.println("2. Mostrar todos los vehículos");
        System.out.println("3. Buscar por fragmento de marca o modelo");
        System.out.println("4. Modificar precio por matrícula");
        System.out.println("5. Eliminar vehículo por matrícula");
        System.out.println("6. Mostrar el vehículo de mayor precio");
        System.out.println("0. Salir");
        System.out.println("------------------------------------------");
    }

    // =========================================================================
    // CAPA DE PERSISTENCIA JSON CON OBJECTMAPPER
    // =========================================================================

    /**
     * Lee el array JSON desde vehiculos.json y lo deserializa directamente
     * en un ArrayList de objetos Vehiculo mediante TypeReference.
     * Controla de forma segura el caso en el que el archivo todavía no exista o esté vacío.
     *
     * @return ArrayList con los vehículos recuperados, o vacío si el archivo no existe.
     */
    public static ArrayList<Vehiculo> cargarVehiculos() {
        File archivo = new File(RUTA_ARCHIVO);

        // Control obligatorio: si el archivo no existe o está vacío, devolvemos un ArrayList vacío
        if (!archivo.exists() || archivo.length() == 0) {
            System.out.println("Aviso: El archivo '" + RUTA_ARCHIVO + "' todavía no existe. Se creará al guardar el primer cambio.");
            return new ArrayList<>();
        }

        try {
            // Deserializamos el array JSON directamente en un ArrayList<Vehiculo> usando TypeReference
            ArrayList<Vehiculo> vehiculos = MAPPER.readValue(archivo, new TypeReference<ArrayList<Vehiculo>>() {});
            if (vehiculos != null) {
                return vehiculos;
            }
            return new ArrayList<>();
        } catch (IOException e) {
            System.err.println("Error al leer el archivo JSON '" + RUTA_ARCHIVO + "': " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Serializa y guarda el ArrayList completo de vehículos como un array JSON formateado.
     * Utiliza writerWithDefaultPrettyPrinter() para generar una salida legible e indentada.
     *
     * @param vehiculos ArrayList actual de vehículos a persistir.
     */
    public static void guardarVehiculos(ArrayList<Vehiculo> vehiculos) {
        File archivo = new File(RUTA_ARCHIVO);

        try {
            // Si la ruta incluye carpetas padre inexistentes, las creamos automáticamente
            File carpetaPadre = archivo.getParentFile();
            if (carpetaPadre != null && !carpetaPadre.exists()) {
                carpetaPadre.mkdirs();
            }

            // Escritura del array JSON con formato tabulado estándar de Jackson
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(archivo, vehiculos);
        } catch (IOException e) {
            System.err.println("Error al guardar los datos en '" + RUTA_ARCHIVO + "': " + e.getMessage());
        }
    }

    // =========================================================================
    // OPERACIONES DEL ENUNCIADO
    // =========================================================================

    /**
     * Operación 1: Da de alta un nuevo vehículo comprobando que no exista otra matrícula igual.
     */
    private static void darDeAltaVehiculo(Scanner scanner, ArrayList<Vehiculo> vehiculos) {
        System.out.println("\n--- ALTA DE NUEVO VEHÍCULO ---");
        String matricula = leerTextoNoVacio(scanner, "Matrícula (ej. 1234BCD): ").toUpperCase();

        // Comprobación de matrícula duplicada (ignorando mayúsculas/minúsculas)
        if (buscarPorMatriculaExacta(vehiculos, matricula) != null) {
            System.out.println("Error: Ya existe un vehículo registrado con la matrícula '" + matricula + "'.");
            return;
        }

        String marca = leerTextoNoVacio(scanner, "Marca: ");
        String modelo = leerTextoNoVacio(scanner, "Modelo: ");
        double precio = leerDoublePositivo(scanner, "Precio (€): ");

        Vehiculo nuevo = new Vehiculo(matricula, marca, modelo, precio);
        vehiculos.add(nuevo);
        guardarVehiculos(vehiculos);

        System.out.println("Vehículo dado de alta y guardado correctamente en '" + RUTA_ARCHIVO + "'.");
    }

    /**
     * Operación 2: Muestra todos los vehículos registrados en formato tabla.
     */
    private static void mostrarTodosLosVehiculos(ArrayList<Vehiculo> vehiculos) {
        System.out.println("\n--- LISTADO DE VEHÍCULOS (" + vehiculos.size() + ") ---");
        if (vehiculos.isEmpty()) {
            System.out.println("No hay vehículos registrados actualmente.");
            return;
        }

        imprimirCabeceraTabla();
        for (Vehiculo v : vehiculos) {
            System.out.println(v);
        }
    }

    /**
     * Operación 3: Busca vehículos cuya marca o modelo contenga el texto introducido
     * (búsqueda insensible a mayúsculas y minúsculas).
     */
    private static void buscarPorMarcaOModelo(Scanner scanner, ArrayList<Vehiculo> vehiculos) {
        System.out.println("\n--- BÚSQUEDA POR FRAGMENTO DE MARCA O MODELO ---");
        if (vehiculos.isEmpty()) {
            System.out.println("No hay vehículos registrados para realizar búsquedas.");
            return;
        }

        String fragmento = leerTextoNoVacio(scanner, "Introduce texto a buscar: ").toLowerCase();
        ArrayList<Vehiculo> coincidencias = new ArrayList<>();

        for (Vehiculo v : vehiculos) {
            boolean coincideMarca = v.getMarca() != null && v.getMarca().toLowerCase().contains(fragmento);
            boolean coincideModelo = v.getModelo() != null && v.getModelo().toLowerCase().contains(fragmento);

            if (coincideMarca || coincideModelo) {
                coincidencias.add(v);
            }
        }

        if (coincidencias.isEmpty()) {
            System.out.println("No se encontraron vehículos que contengan '" + fragmento + "' en su marca o modelo.");
        } else {
            System.out.println("Coincidencias encontradas (" + coincidencias.size() + "):");
            imprimirCabeceraTabla();
            for (Vehiculo v : coincidencias) {
                System.out.println(v);
            }
        }
    }

    /**
     * Operación 4: Localiza un vehículo por matrícula y actualiza su precio en memoria y en disco.
     */
    private static void modificarPrecioPorMatricula(Scanner scanner, ArrayList<Vehiculo> vehiculos) {
        System.out.println("\n--- MODIFICAR PRECIO ---");
        if (vehiculos.isEmpty()) {
            System.out.println("No hay vehículos registrados.");
            return;
        }

        String matricula = leerTextoNoVacio(scanner, "Introduce la matrícula del vehículo: ").toUpperCase();
        Vehiculo encontrado = buscarPorMatriculaExacta(vehiculos, matricula);

        if (encontrado == null) {
            System.out.println("No se encontró ningún vehículo con matrícula '" + matricula + "'.");
            return;
        }

        System.out.printf("Vehículo localizado: %s %s (Precio actual: %.2f €)%n",
                encontrado.getMarca(), encontrado.getModelo(), encontrado.getPrecio());

        double nuevoPrecio = leerDoublePositivo(scanner, "Introduce el nuevo precio (€): ");
        encontrado.setPrecio(nuevoPrecio);
        guardarVehiculos(vehiculos);

        System.out.println("Precio actualizado y guardado correctamente en '" + RUTA_ARCHIVO + "'.");
    }

    /**
     * Operación 5: Elimina un vehículo a partir de su matrícula usando Iterator para evitar
     * ConcurrentModificationException, y persiste el cambio en vehiculos.json.
     */
    private static void eliminarVehiculoPorMatricula(Scanner scanner, ArrayList<Vehiculo> vehiculos) {
        System.out.println("\n--- ELIMINAR VEHÍCULO ---");
        if (vehiculos.isEmpty()) {
            System.out.println("No hay vehículos registrados para eliminar.");
            return;
        }

        String matricula = leerTextoNoVacio(scanner, "Introduce la matrícula del vehículo a eliminar: ").toUpperCase();
        boolean eliminado = false;

        Iterator<Vehiculo> iterador = vehiculos.iterator();
        while (iterador.hasNext()) {
            Vehiculo actual = iterador.next();
            if (actual.getMatricula() != null && actual.getMatricula().equalsIgnoreCase(matricula)) {
                iterador.remove();
                eliminado = true;
                break;
            }
        }

        if (eliminado) {
            guardarVehiculos(vehiculos);
            System.out.println("Vehículo con matrícula '" + matricula + "' eliminado correctamente.");
        } else {
            System.out.println("No se encontró ningún vehículo con matrícula '" + matricula + "'.");
        }
    }

    /**
     * Operación 6: Calcula y muestra el vehículo (o vehículos, en caso de empate) de mayor precio.
     */
    private static void mostrarVehiculoMayorPrecio(ArrayList<Vehiculo> vehiculos) {
        System.out.println("\n--- VEHÍCULO DE MAYOR PRECIO ---");
        if (vehiculos.isEmpty()) {
            System.out.println("No hay vehículos registrados.");
            return;
        }

        // Paso 1: localizar el precio máximo recorriendo la lista
        double precioMaximo = vehiculos.get(0).getPrecio();
        for (Vehiculo v : vehiculos) {
            if (v.getPrecio() > precioMaximo) {
                precioMaximo = v.getPrecio();
            }
        }

        // Paso 2: mostrar todos los vehículos que alcanzan ese precio máximo (controla empates)
        imprimirCabeceraTabla();
        for (Vehiculo v : vehiculos) {
            if (Double.compare(v.getPrecio(), precioMaximo) == 0) {
                System.out.println(v);
            }
        }
    }

    // =========================================================================
    // MÉTODOS AUXILIARES DE BÚSQUEDA, FORMATO Y VALIDACIÓN DE ENTRADA
    // =========================================================================

    /**
     * Busca un vehículo por matrícula exacta sin distinguir mayúsculas/minúsculas.
     */
    private static Vehiculo buscarPorMatriculaExacta(ArrayList<Vehiculo> vehiculos, String matricula) {
        for (Vehiculo v : vehiculos) {
            if (v.getMatricula() != null && v.getMatricula().equalsIgnoreCase(matricula)) {
                return v;
            }
        }
        return null;
    }

    /**
     * Imprime la cabecera alineada de la tabla de vehículos.
     */
    private static void imprimirCabeceraTabla() {
        System.out.printf("%-12s | %-15s | %-18s | %12s%n", "MATRÍCULA", "MARCA", "MODELO", "PRECIO");
        System.out.println("------------------------------------------------------------------");
    }

    /**
     * Solicita una cadena de texto no vacía al usuario.
     */
    private static String leerTextoNoVacio(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("El campo no puede quedar vacío. Inténtalo de nuevo.");
        }
    }

    /**
     * Lee un número entero de forma segura evitando el fallo del salto de línea de Scanner.
     */
    private static int leerEntero(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Entrada no válida. Debes introducir un número entero.");
            }
        }
    }

    /**
     * Lee un número decimal positivo. Acepta tanto punto como coma decimal
     * (por ejemplo: 18500.50 o 18500,50) para evitar errores habituales en el aula.
     */
    private static double leerDoublePositivo(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim().replace(',', '.');
            try {
                double valor = Double.parseDouble(entrada);
                if (valor > 0) {
                    return valor;
                }
                System.out.println("El precio debe ser mayor que 0.");
            } catch (NumberFormatException e) {
                System.out.println("Formato numérico incorrecto. Ejemplo válido: 19450.50");
            }
        }
    }
}