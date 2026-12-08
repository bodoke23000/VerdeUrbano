package cl.duoc.model;

public class Solicitante {

    private String codigo;
    private String nombre;
    private String correo;
    private int id;

    public Solicitante(String codigo, String nombre, String correo) {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El id no puede ser negativo");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("ENT-[0-9]{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato ENT-0001");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo no puede estar vacío");
        }
        if (!correo.contains("@")) {
            throw new IllegalArgumentException("El correo debe contener un arroba");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
