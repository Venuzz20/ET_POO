package cl.duoc.herramientas.model;

import java.util.Objects;

/**
 * Categoría de la herramienta (Corte, Medición, etc.).
 * Cada Herramienta mantiene una referencia a su Categoria: colaboración entre objetos.
 */
public class Categoria {

    private long id;
    private String nombre;

    public Categoria(long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Categoria)) {
            return false;
        }
        return id == ((Categoria) otro).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /** El ComboBox de la vista usa toString() para mostrar la categoría. */
    @Override
    public String toString() {
        return nombre;
    }
}
