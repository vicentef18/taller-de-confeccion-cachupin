package cl.duoc.tallerdeconfeccioncachupin.model;

public class Pantalon extends Prenda
{
    public static final String TIPO = "Pantalon";
    public static final int PRECIO_BASE = 15000;
    public static final int RECARGO_TIRO_ALTO = 5000;

    private String tipoCorte;
    private String tipoTiro;

    public Pantalon(String codigo, String color, int cantidad, String estado, Cliente cliente, String tipoCorte, String tipoTiro) {
        super(codigo, color, cantidad, estado, cliente);
        setTipoCorte(tipoCorte);
        setTipoTiro(tipoTiro);
    }

    public String getTipoCorte() {
        return tipoCorte;
    }

    public void setTipoCorte(String tipoCorte) {
        if (tipoCorte == null || tipoCorte.isBlank()) {
            throw new IllegalArgumentException("Seleccione el tipo de corte");
        }
        this.tipoCorte = tipoCorte.trim();
    }

    public String getTipoTiro() {
        return tipoTiro;
    }

    public void setTipoTiro(String tipoTiro) {
        if (tipoTiro == null || tipoTiro.isBlank()) {
            throw new IllegalArgumentException("Seleccione el tipo de tiro");
        }
        this.tipoTiro = tipoTiro.trim();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecio(){
        int precioUnitario = PRECIO_BASE;
        if (tipoTiro.equalsIgnoreCase("alto")){
            precioUnitario +=  RECARGO_TIRO_ALTO;
        }
        return precioUnitario * getCantidad();
    }
}
