package UD01.Examenes;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa una mascota virtual cuyo estado puede guardarse y recuperarse
 * desde un fichero binario mediante serialización de objetos.
 */
public class Mascota implements Serializable {

    // Identificador de versión para garantizar la compatibilidad al deserializar
    private static final long serialVersionUID = 1L;

    // Constantes para evitar "números mágicos" en el control de límites
    private static final int VALOR_MINIMO = 0;
    private static final int VALOR_MAXIMO = 100;

    private String nombre;
    private int energia;
    private int hambre;
    private List<String> enfermedades;

    /**
     * Constructor que crea una nueva mascota con sus valores iniciales por defecto.
     *
     * @param nombre Nombre elegido para la mascota.
     */
    public Mascota(String nombre) {
        this.nombre = nombre;
        this.energia = VALOR_MAXIMO; // Empieza con 100 de energía
        this.hambre = VALOR_MINIMO;  // Empieza con 0 de hambre
        // Es fundamental inicializar la lista para evitar NullPointerException
        this.enfermedades = new ArrayList<>();
    }

    // --- Métodos de comportamiento (lógica de negocio) ---

    /**
     * Jugar reduce la energía en 20 puntos (sin bajar de 0)
     * y aumenta el hambre en 10 puntos (sin superar 100).
     */
    public void jugar() {
        this.energia = this.energia - 20;
        if (this.energia < VALOR_MINIMO) {
            this.energia = VALOR_MINIMO;
        }

        this.hambre = this.hambre + 10;
        if (this.hambre > VALOR_MAXIMO) {
            this.hambre = VALOR_MAXIMO;
        }
    }

    /**
     * Comer reduce el hambre en 20 puntos (sin bajar de 0)
     * y aumenta la energía en 10 puntos (sin superar 100).
     */
    public void comer() {
        this.hambre = this.hambre - 20;
        if (this.hambre < VALOR_MINIMO) {
            this.hambre = VALOR_MINIMO;
        }

        this.energia = this.energia + 10;
        if (this.energia > VALOR_MAXIMO) {
            this.energia = VALOR_MAXIMO;
        }
    }

    /**
     * Dormir recupera por completo la energía hasta 100.
     */
    public void dormir() {
        this.energia = VALOR_MAXIMO;
    }

    /**
     * Añade una nueva dolencia al historial de enfermedades de la mascota.
     *
     * @param dolencia Descripción de la enfermedad.
     */
    public void enfermar(String dolencia) {
        if (dolencia != null && !dolencia.trim().isEmpty()) {
            this.enfermedades.add(dolencia.trim());
        }
    }

    // --- Getters y Setters ---

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getEnergia() {
        return energia;
    }

    public void setEnergia(int energia) {
        if (energia < VALOR_MINIMO) {
            this.energia = VALOR_MINIMO;
        } else if (energia > VALOR_MAXIMO) {
            this.energia = VALOR_MAXIMO;
        } else {
            this.energia = energia;
        }
    }

    public int getHambre() {
        return hambre;
    }

    public void setHambre(int hambre) {
        if (hambre < VALOR_MINIMO) {
            this.hambre = VALOR_MINIMO;
        } else if (hambre > VALOR_MAXIMO) {
            this.hambre = VALOR_MAXIMO;
        } else {
            this.hambre = hambre;
        }
    }

    public List<String> getEnfermedades() {
        return enfermedades;
    }

    public void setEnfermedades(List<String> enfermedades) {
        if (enfermedades != null) {
            this.enfermedades = enfermedades;
        } else {
            this.enfermedades = new ArrayList<>();
        }
    }

    /**
     * Devuelve una representación clara y legible del estado actual de la mascota.
     */
    @Override
    public String toString() {
        String historial;
        if (enfermedades.isEmpty()) {
            historial = "Ninguna (sana)";
        } else {
            historial = enfermedades.toString();
        }

        return "\n=== ESTADO DE LA MASCOTA ==="
                + "\nNombre:       " + nombre
                + "\nEnergía:      " + energia + " / 100"
                + "\nHambre:       " + hambre + " / 100"
                + "\nEnfermedades: " + historial
                + "\n============================";
    }
}
