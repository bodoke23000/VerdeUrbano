package cl.duoc.model;

public abstract class OrdenJardineria {
    private String codigo;
    private String descripcion;
    private int cantidadVisitas;
    private String estado;
    private Solicitante solicitante;

    //Hola

    //Testing


    public OrdenJardineria(String codigo, String descripcion, int cantidadVisitas, String estado, Solicitante solicitante) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadVisitas = cantidadVisitas;
        this.estado = estado;
        this.solicitante = solicitante;
    }


}
