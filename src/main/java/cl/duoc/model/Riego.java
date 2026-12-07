package cl.duoc.model;

public class Riego extends OrdenJardineria implements Resumible{
    private String sistema;
    private String sector;

    public Riego(String codigo, String descripcion, int cantidadVisitas, String estado, Solicitante solicitante, String sistema, String sector) {
        super(codigo, descripcion, cantidadVisitas, estado, solicitante);
        setSistema(sistema);
        setSector(sector);
    }

    public String getSistema() {
        return sistema;
    }

    public void setSistema(String sistema) {
        if("Goteo".equalsIgnoreCase(sistema)) {
            this.sistema = "Goteo";
        } else if ("Aspersion".equalsIgnoreCase(sistema)) {
            this.sistema = "Aspersion";
        }else {
            throw new IllegalArgumentException("El sistema debe ser Aspersion o Goteo");
        }
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        if("Interior".equalsIgnoreCase(sector)) {
            this.sector = "Interior";
        } else if ("Exterior".equalsIgnoreCase(sector)) {
            this.sector = "Exterior";
        }else {
            throw new IllegalArgumentException("El sector debe ser Interior o Exterior");
        }
    }

    @Override
    public String getTipo() {
        return "Riego";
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

    @Override
    public String obtenerResumen() {
        return "Riego "+getCodigo()+": "+getDescripcion()+" "+getCantidadVisitas()+
                " visitas, "+"sistema de "+getSistema()+", sector "+getSector()+
                ", Solicitante: "+getSolicitante();
    }
}
