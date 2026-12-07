package cl.duoc.model;

public class Riego extends OrdenJardineria{
    private String sistema;
    private String sector;

    public Riego(String codigo, String descripcion, int cantidadVisitas, String estado, Solicitante solicitante, String sistema, String sector) {
        super(codigo, descripcion, cantidadVisitas, estado, solicitante);
        this.sistema = sistema;
        this.sector = sector;
    }

    public String getSistema() {
        return sistema;
    }

    public void setSistema(String sistema) {
        this.sistema = sistema;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    @Override
    public String getTipo() {
        return "";
    }

    public int sectorPrecio(){
        if (getSector().equals("Interior")){
            return 0;
        } else if (getSector().equals("Exterior")) {
            return 500;
        } else {
            throw new IllegalArgumentException("El sector debe ser Interior o Exterior");
        }
    }

    public int sistemaPrecio(){
        if (getSistema().equals("Goteo")){
            return 2000;
        } else if (getSistema().equals("Aspersion")) {
            return 3500;
        } else {
            throw new IllegalArgumentException("El sistema debe ser Goteo o Aspersion");
        }
    }

    @Override
    public double calcularValor() {
        return getCantidadVisitas()*(sistemaPrecio()+sectorPrecio());
    }
}
