package cl.duoc.model;

public class Poda extends OrdenJardineria implements Resumible{

    public static final String TIPO = "Poda";
    public static final String ALT_BAJA = "Baja";
    public static final String ALT_ALTA = "Alta";
    private static final double TARIFA_BAJA = 50;
    private static final double TARIFA_ALTA = 150;

    private int plantas;
    private String altura;

    public Poda(String codigo, String descripcion, int cantidadVisitas, String estado, Solicitante solicitante, int plantas, String altura) {
        super(codigo, descripcion, cantidadVisitas, estado, solicitante);
        setPlantas(plantas);
        setAltura(altura);
    }

    public int getPlantas() {
        return plantas;
    }

    public void setPlantas(int plantas) {
        if (plantas < 1 || plantas > 500) {
            throw new IllegalArgumentException("Las plantas deben ser entre 1 y 500");
        }
        this.plantas = plantas;
    }

    public String getAltura() {
        return altura;
    }

    public void setAltura(String altura) {
        if (ALT_BAJA.equalsIgnoreCase(altura)) {
            this.altura = ALT_BAJA;
        } else if (ALT_ALTA.equalsIgnoreCase(altura)) {
            this.altura = ALT_ALTA;
        } else {
            throw new IllegalArgumentException("La altura debe ser alta o baja");
        }
    }

    @Override
    public double calcularValor() {
    if (ALT_ALTA.equals(this.altura)) {
            return getCantidadVisitas() * getPlantas() * TARIFA_ALTA;
        }else{
            return getCantidadVisitas() * getPlantas() * TARIFA_BAJA;
        }
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String obtenerResumen() {
        return "Poda " + getCodigo() + ": " + getDescripcion() + " " + getCantidadVisitas() +
                " visitas, " + plantas + " plantas, altura " + altura + " Solicitante: "
                + getSolicitante();
    }
}
