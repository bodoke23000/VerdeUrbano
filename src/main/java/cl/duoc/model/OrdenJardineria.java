package cl.duoc.model;

public abstract class OrdenJardineria {

    private String codigo;
    private String descripcion;
    private int cantidadVisitas;
    private String estado;
    private Solicitante solicitante;
    private int id;

    protected OrdenJardineria(String codigo, String descripcion, int cantidadVisitas, String estado, Solicitante solicitante) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadVisitas(cantidadVisitas);
        setSolicitante(solicitante);
        setEstado(estado);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El id no puede ser negativo");
        }
        if (this.id != 0 && this.id != id) {
            throw new IllegalArgumentException(
                    "El id no se puede modificar una vez asignado");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (id != 0){
            throw new  IllegalArgumentException("El código no se puede modificar");
        }
        if (codigo == null || !codigo.trim().matches("JAR-[0-9]{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato JAR-0001");
        }
        this.codigo = codigo.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("El descripcion no puede ser nulo");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadVisitas() {
        return cantidadVisitas;
    }

    public void setCantidadVisitas(int cantidadVisitas) {
        if (cantidadVisitas < 1 || cantidadVisitas > 100) {
            throw new IllegalArgumentException("El cantidad visitas debe ser entre 1 y 100");
        }
        this.cantidadVisitas = cantidadVisitas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException(
                    "El estado no puede estar vacío");
        }
        String nuevoEstado = estado.trim();
        if (!"Pendiente".equals(nuevoEstado)
                && !"En proceso".equals(nuevoEstado)
                && !"Finalizada".equals(nuevoEstado)) {
            throw new IllegalArgumentException(
                    "El estado debe ser Pendiente, En proceso o Finalizada");
        }
        if (this.estado != null && !this.estado.equals(nuevoEstado)) {
            boolean avancePermitido =
                    ("Pendiente".equals(this.estado)
                            && "En proceso".equals(nuevoEstado))
                            || ("En proceso".equals(this.estado)
                            && "Finalizada".equals(nuevoEstado));
            if (!avancePermitido) {
                throw new IllegalArgumentException(
                        "Solo se permite avanzar al siguiente estado");
            }
        }
        this.estado = nuevoEstado;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Solicitante solicitante) {
        if (solicitante == null) {
            throw new IllegalArgumentException("La solicitud debe pertenecer a alguien");
        }
        this.solicitante = solicitante;
    }

    public abstract String getTipo();

    public abstract double calcularValor();
}
