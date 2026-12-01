package UD01.Ejemplos.JACKSON;

import java.util.List;

public class Alumno {

    private int id;
    private String nombre;
    private String curso;
    private boolean aprobado;
    private List<String> modulos;

    // OBLIGATORIO para Jackson: constructor vacío para poder instanciar el objeto al deserializar
    public Alumno() {
    }

    public Alumno(int id, String nombre, String curso, boolean aprobado, List<String> modulos) {
        this.id = id;
        this.nombre = nombre;
        this.curso = curso;
        this.aprobado = aprobado;
        this.modulos = modulos;
    }

    // Getters y Setters (Jackson los utiliza para leer y asignar cada campo del JSON)
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        this.curso = curso;
    }

    public boolean isAprobado() {
        return aprobado;
    }

    public void setAprobado(boolean aprobado) {
        this.aprobado = aprobado;
    }

    public List<String> getModulos() {
        return modulos;
    }

    public void setModulos(List<String> modulos) {
        this.modulos = modulos;
    }

    @Override
    public String toString() {
        return "Alumno{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", curso='" + curso + '\'' +
                ", aprobado=" + aprobado +
                ", modulos=" + modulos +
                '}';
    }
}