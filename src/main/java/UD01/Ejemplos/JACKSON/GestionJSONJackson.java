package UD01.Ejemplos.JACKSON;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class GestionJSONJackson {

    private static final String RUTA_ARCHIVO = "datos/alumno.json";

    public static void main(String[] args) {
        // 1. Crear el objeto en memoria
        Alumno laura = new Alumno(
                101,
                "Laura",
                "2 DAM",
                true,
                List.of("Acceso a Datos", "Programación Multimedia")
        );

        //System.out.println("--- INICIANDO ESCRITURA DE JSON ---");
        //escribirJSON(laura);

        System.out.println("\n--- INICIANDO LECTURA DE JSON ---");
        Alumno alumnoRecuperado = leerJSON();

        if (alumnoRecuperado != null) {
            System.out.println("Objeto recuperado en memoria:");
            System.out.println(alumnoRecuperado);
            System.out.println("Primer módulo: " + alumnoRecuperado.getModulos().get(0));
        }
    }

    // SERIALIZACIÓN: Objeto Java -> Archivo JSON
    public static void escribirJSON(Alumno alumno) {
        ObjectMapper mapper = new ObjectMapper();
        // Activar el formato tabulado (equivalente al OutputKeys.INDENT de DOM)
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        File archivoSalida = new File(RUTA_ARCHIVO);

        // Crear la carpeta padre si no existe
        if (archivoSalida.getParentFile() != null && !archivoSalida.getParentFile().exists()) {
            archivoSalida.getParentFile().mkdirs();
        }

        try {
            mapper.writeValue(archivoSalida, alumno);
            System.out.println("Archivo '" + RUTA_ARCHIVO + "' generado correctamente.");
        } catch (IOException e) {
            System.err.println("Error al escribir el JSON: " + e.getMessage());
        }
    }

    // DESERIALIZACIÓN: Archivo JSON -> Objeto Java
    public static Alumno leerJSON() {
        File archivoEntrada = new File(RUTA_ARCHIVO);

        if (!archivoEntrada.exists()) {
            System.err.println("Error: El archivo no existe en " + archivoEntrada.getAbsolutePath());
            return null;
        }

        ObjectMapper mapper = new ObjectMapper();

        try {
            return mapper.readValue(archivoEntrada, Alumno.class);
        } catch (IOException e) {
            System.err.println("Error al leer el JSON: " + e.getMessage());
            return null;
        }
    }
}